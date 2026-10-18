package com.APi.LiveScore.notification;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.APi.LiveScore.model.fixturesModel.Events;
import com.APi.LiveScore.model.fixturesModel.FixtureModel;
import com.APi.LiveScore.persistence.service.FavoriteService;
import com.APi.LiveScore.utils.CacheManagerUtils;

@Component
public class FootballNotificationManager {

	private static final Logger log = LoggerFactory.getLogger(FootballNotificationManager.class);

	private final Map<String, Integer> lastEventCountMap = new ConcurrentHashMap<>();

	@Autowired
	private FirebaseMessagingService fcmService;
	@Autowired
	private FavoriteService favService;
	@Autowired
	private CacheManagerUtils cacheManager;
	@Autowired
	private MatchStateStore matchStateStore;

	public void processEvents(List<FixtureModel> currentFixtures) {
		log.info("[PROCESS] {} maç işleniyor", currentFixtures.size());

		if (!matchStateStore.hasPreviousSnapshot()) {
			log.info("[PROCESS] İlk snapshot alınıyor, bildirim gönderilmeyecek");
			matchStateStore.detectFinishedMatches(currentFixtures);
			// İlk çalışmada mevcut event sayılarını hafızaya alalım ki ilk dakikada gol
			// varsa kaçmasın
			for (FixtureModel match : currentFixtures) {
				int count = (match.getEvents() != null) ? match.getEvents().size() : 0;
				lastEventCountMap.put(String.valueOf(match.getFixture().getId()), count);
			}
			return;
		}

		List<FixtureModel> finishedMatches = matchStateStore.detectFinishedMatches(currentFixtures);
		for (FixtureModel match : finishedMatches) {
			handleMatchFinished(match);
			lastEventCountMap.remove(String.valueOf(match.getFixture().getId()));
		}

		for (FixtureModel match : currentFixtures) {
			String matchId = String.valueOf(match.getFixture().getId());
			List<Events> events = match.getEvents();
			int currentEventCount = (events != null) ? events.size() : 0;

			cacheManager.updateFixtureCache(match);

			Integer previousCount = lastEventCountMap.get(matchId);

			if (previousCount == null) {
				log.info("[PROCESS] Yeni canlı maç yakalandı: id={}", matchId);
				handleMatchStart(match);
				previousCount = 0;
			}

			if (currentEventCount > previousCount) {
				log.info("[PROCESS] Maç {} yeni event sayısı: {} -> {}", matchId, previousCount, currentEventCount);
				for (int i = previousCount; i < currentEventCount; i++) {
					Events newEvent = events.get(i);
					handleNewEvent(match, newEvent, match.getTeams().getHome().getLogo());
				}
			}

			lastEventCountMap.put(matchId, currentEventCount);
		}

		String dateString = java.time.ZonedDateTime.now(java.time.ZoneId.of("Europe/Istanbul"))
				.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd"));
		cacheManager.updateFixturesCache(currentFixtures, dateString, "Europe/Istanbul");
	}

	public void handleNewEvent(FixtureModel match, Events event, String url) {
		String eventType = (event.getType() != null) ? event.getType() : "Gelişme";

		if ("Card".equalsIgnoreCase(eventType) || "subst".equalsIgnoreCase(eventType)) {
			return;
		}

		String title = "Maç Gelişmesi";
		String body = "";
		String id = match.getFixture().getId();

		String playerName = (event.getPlayer() != null) ? Optional.ofNullable(event.getPlayer().getName()).orElse("")
				: "";
		String time = (event.getTime() != null && event.getTime().getElapsed() != 0
				&& event.getTime().getElapsed() != 0) ? event.getTime().getElapsed() + "'" : "";

		String homeTeam = match.getTeams().getHome().getName();
		String awayTeam = match.getTeams().getAway().getName();
		Integer homeGoals = match.getGoals().getHome();
		Integer awayGoals = match.getGoals().getAway();

		switch (eventType) {

		case "Goal":

			title = homeTeam + " - " + awayTeam;

			body = homeGoals + "-" + awayGoals + " " + playerName + " " + time + " (" + event.getDetail() + ")";

			break;

		case "Var":

			title = "VAR Kontrolü";

			String varDetail = (event.getDetail() != null) ? event.getDetail() : "Karar bekleniyor...";

			body = String.format("%s Olay: %s\n🏁 %s %s - %s %s", time, varDetail, homeTeam, homeGoals, awayGoals,

					awayTeam);

			break;

		default:

			body = String.format("%s (%s)\n🏁 %s %d - %d %s", time, eventType, homeTeam, homeGoals, awayGoals,

					awayTeam);

			break;

		}

		// Her olay için BENZERSİZ bir ID (deduplication için kritik)
		String eventUniqueId = id + "_" + (event.getTime() != null ? event.getTime().getElapsed() : "0") + "_"
				+ eventType + "_" + System.currentTimeMillis();

		Map<String, String> data = new HashMap<>();
		data.put("click_action", "FLUTTER_NOTIFICATION_CLICK");
		data.put("status", "done");
		data.put("screen", "MatchDetail");
		data.put("fixtureId", id);
		data.put("eventId", eventUniqueId);
		data.put("title", title);
		data.put("body", body);
		if (url != null) {
			data.put("logo", url);
		}
		// Dil-bağımsız alanlar: metni telefon kullanıcının diline göre oluşturur
		data.put("type", "Goal".equals(eventType) ? "GOAL" : "Var".equals(eventType) ? "VAR" : "EVENT");
		data.put("eventType", eventType);
		data.put("home", Objects.toString(homeTeam, ""));
		data.put("away", Objects.toString(awayTeam, ""));
		data.put("homeGoals", Objects.toString(homeGoals, "0"));
		data.put("awayGoals", Objects.toString(awayGoals, "0"));
		data.put("player", playerName);
		data.put("minute", event.getTime() != null ? String.valueOf(event.getTime().getElapsed()) : "");
		data.put("detail", Objects.toString(event.getDetail(), ""));

		Integer playerId = null;
		if (event.getPlayer() != null && event.getPlayer().getId() != null) {
			try {
				playerId = Integer.valueOf(String.valueOf(event.getPlayer().getId()));
			} catch (NumberFormatException e) {
				log.warn("[EVENT] Player ID parse hatası: {}", event.getPlayer().getId());
			}
		}

		Integer homeTeamId = (match.getTeams().getHome() != null) ? match.getTeams().getHome().getId() : null;
		Integer awayTeamId = (match.getTeams().getAway() != null) ? match.getTeams().getAway().getId() : null;

		
		
		Set<String> uniqueTokens = new HashSet<>();
		if (playerId != null)
			uniqueTokens.addAll(favService.getTokensByPlayerId(playerId, NotificationType.GOAL));
		if (homeTeamId != null)
			uniqueTokens.addAll(favService.getTokensByTeamId(homeTeamId, NotificationType.GOAL));
		if (awayTeamId != null)
			uniqueTokens.addAll(favService.getTokensByTeamId(awayTeamId, NotificationType.GOAL));

		if ("Goal".equalsIgnoreCase(eventType))
			uniqueTokens.addAll(getLeagueTokens(match, NotificationType.GOAL));
		
		List<String> allTokens = new ArrayList<>(uniqueTokens);

		if (!allTokens.isEmpty()) {
			log.info("[EVENT] {} token'a event bildirimi gönderiliyor. EventId={}", allTokens.size(), eventUniqueId);
			fcmService.sendMulticastNotification(allTokens, data);
		}
	}

	public void handleMatchStart(FixtureModel match) {
		String id = match.getFixture().getId();
		String title = "Maç Başladı! 🟢";
		String body = match.getTeams().getHome().getName() + " - " + match.getTeams().getAway().getName();

		Integer homeTeamId = (match.getTeams().getHome() != null) ? match.getTeams().getHome().getId() : null;
		Integer awayTeamId = (match.getTeams().getAway() != null) ? match.getTeams().getAway().getId() : null;

		Set<String> uniqueTokens = new HashSet<>();
		if (homeTeamId != null)
			uniqueTokens.addAll(favService.getTokensByTeamId(homeTeamId, NotificationType.MATCH_STATUS));
		if (awayTeamId != null)
			uniqueTokens.addAll(favService.getTokensByTeamId(awayTeamId, NotificationType.MATCH_STATUS));
		uniqueTokens.addAll(getLeagueTokens(match, NotificationType.MATCH_STATUS));
		List<String> allTokens = new ArrayList<>(uniqueTokens);

		if (!allTokens.isEmpty()) {
			Map<String, String> extra = new HashMap<>();
			extra.put("type", "MATCH_START");
			extra.put("home", match.getTeams().getHome().getName());
			extra.put("away", match.getTeams().getAway().getName());
			fcmService.sendNotificationStartedOfMatches(allTokens, title, body, id, extra);
		}
	}

	public void handleMatchFinished(FixtureModel match) {
		String homeTeam = match.getTeams().getHome().getName();
		String awayTeam = match.getTeams().getAway().getName();
		String id = match.getFixture().getId();
		int homeScore = (match.getGoals().getHome() != null) ? match.getGoals().getHome() : 0;
		int awayScore = (match.getGoals().getAway() != null) ? match.getGoals().getAway() : 0;

		String title = "Maç Bitti 🏁";
		String body = homeTeam + " " + homeScore + " - " + awayScore + " " + awayTeam;

		Integer homeTeamId = (match.getTeams().getHome() != null) ? match.getTeams().getHome().getId() : null;
		Integer awayTeamId = (match.getTeams().getAway() != null) ? match.getTeams().getAway().getId() : null;
		String dateString = java.time.ZonedDateTime.now(java.time.ZoneId.of("Europe/Istanbul"))
				.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd"));
		cacheManager.updateFinishedFixtureCache(match, dateString, "Europe/Istanbul");
		
		Set<String> uniqueTokens = new HashSet<>();
		if (homeTeamId != null)
			uniqueTokens.addAll(favService.getTokensByTeamId(homeTeamId, NotificationType.MATCH_STATUS));
		if (awayTeamId != null)
			uniqueTokens.addAll(favService.getTokensByTeamId(awayTeamId, NotificationType.MATCH_STATUS));
		uniqueTokens.addAll(getLeagueTokens(match, NotificationType.MATCH_STATUS));

		List<String> allTokens = new ArrayList<>(uniqueTokens);

		if (!allTokens.isEmpty()) {
			Map<String, String> extra = new HashMap<>();
			extra.put("type", "MATCH_END");
			extra.put("home", homeTeam);
			extra.put("away", awayTeam);
			extra.put("homeGoals", String.valueOf(homeScore));
			extra.put("awayGoals", String.valueOf(awayScore));
			fcmService.sendNotificationFinishedOfMatches(allTokens, title, body, id, extra);
		}
	}
	
	private List<String> getLeagueTokens(FixtureModel match, NotificationType type) {
		try {
			if (match.getLeague() == null || match.getLeague().getId() == null) return List.of();
			long leagueId = Long.parseLong(match.getLeague().getId().trim());
			return favService.getTokensByLeagueId(leagueId, type);
		} catch (Exception e) {
			log.warn("[LEAGUE] Lig token'ları alınamadı: {}", e.getMessage());
			return List.of();
		}
	}
}