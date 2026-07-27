package com.APi.LiveScore.notification;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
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
			return;
		}

		List<FixtureModel> finishedMatches = matchStateStore.detectFinishedMatches(currentFixtures);
		if (!finishedMatches.isEmpty()) {
			log.info("[PROCESS] {} maç bitti", finishedMatches.size());
		}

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
				log.info("[PROCESS] Yeni maç başladı: id={} elapsed={}", matchId,
						match.getFixture().getStatus().getElapsed());
				handleMatchStart(match);
				previousCount = 0;
			}

			if (currentEventCount > previousCount) {
				log.info("[PROCESS] Maç {} yeni event: {} -> {}", matchId, previousCount, currentEventCount);
				for (int i = previousCount; i < currentEventCount; i++) {
					Events newEvent = events.get(i);
					handleNewEvent(match, newEvent, match.getTeams().getHome().getLogo());
				}
			}

			lastEventCountMap.put(matchId, currentEventCount);
		}

		String dateString = java.time.ZonedDateTime.now(java.time.ZoneId.of("Europe/Istanbul"))
				.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd"));
		log.info("[PROCESS] fixturesByDate cache güncelleniyor, tarih={}", dateString);
		cacheManager.updateFixturesCache(currentFixtures, dateString, "Europe/Istanbul");
	}

	
	@Async("handleNewEvent")
	public void handleNewEvent(FixtureModel match, Events event, String url) {
		log.info("[EVENT] Maç={} tip={} oyuncu={} dakika={}", match.getFixture().getId(), event.getType(),
				event.getPlayer() != null ? event.getPlayer().getName() : "?",
				event.getTime() != null ? event.getTime().getElapsed() : "?");

		String eventType = (event.getType() != null) ? event.getType() : "Gelişme";

		// Yalnızca bildirim atmak istediğimiz event tiplerini işleyelim
		if ("Card".equals(eventType) || "subst".equals(eventType)) {
			return; // Kart ve Oyuncu Değişikliklerinde bildirim atılmıyor
		}

		String title = "Maç Gelişmesi";
		String body = "";
		String id = match.getFixture().getId();

		String playerName = (event.getPlayer() != null) ? Optional.ofNullable(event.getPlayer().getName()).orElse("")
				: "";
		String time = (event.getTime() != null && event.getTime().getElapsed() != 0)
				? event.getTime().getElapsed() + "'"
				: "";

		String homeTeam = match.getTeams().getHome().getName();
		String awayTeam = match.getTeams().getAway().getName();
		Integer homeGoals = match.getGoals().getHome();
		Integer awayGoals = match.getGoals().getAway();

		// 1. Olay Tipine Göre Metinleri Hazırla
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

		// 2. Data Map'ini ve Unique ID'yi Hazırla (İstediğiniz Kısım Buraya Geliyor)
		String eventUniqueId = id + "_"
				+ (event.getTime() != null ? event.getTime().getElapsed() : System.currentTimeMillis());

		Map<String, String> data = new HashMap<>();
		data.put("click_action", "FLUTTER_NOTIFICATION_CLICK");
		data.put("status", "done");
		data.put("screen", "MatchDetail");
		data.put("fixtureId", id);
		data.put("eventId", eventUniqueId); // React Native / Notifee tarafında Deduplication için
		data.put("title", title);
		data.put("body", body);
		if (url != null) {
			data.put("logo", url);
		}

		// 3. Hedef Token'ları Bul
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
			uniqueTokens.addAll(favService.getTokensByPlayerId(playerId));
		if (homeTeamId != null)
			uniqueTokens.addAll(favService.getTokensByTeamId(homeTeamId));
		if (awayTeamId != null)
			uniqueTokens.addAll(favService.getTokensByTeamId(awayTeamId));

		List<String> allTokens = new ArrayList<>();//(uniqueTokens);
		allTokens.add("fXGtKFzNQcu9d8-OAA7FMV:APA91bG5D79xNUqfciYIm-C2iUI7aoK8Fn3yfAKBd2LoJlW86AYzSc2vx8ZQS8sNx-ARx8IHI6f7XUnwR-BPBv1orgVANuJ6rgxHeSAKrRP9gR-Nz7KVi_U");

		// 4. Güncellenmiş Servise Data Map'ini Gönder
		if (!allTokens.isEmpty()) {
			log.info("[EVENT] {} token'a bildirim gönderiliyor", allTokens.size());
			fcmService.sendMulticastNotification(allTokens, data);
		} else {
			log.debug("[EVENT] Maç={} için token bulunamadı, bildirim atlandı", id);
		}
	}

	// Yeni eklenen maçlar için yardımcı fonksiyon
	@Async("handleMatchStart")
	public void handleMatchStart(FixtureModel match) {
		log.info("[MATCH_START] {} vs {}", match.getTeams().getHome().getName(), match.getTeams().getAway().getName());
		String id = match.getFixture().getId();
		String title = "The match has started";
		String body = match.getTeams().getHome().getName() + " - " + match.getTeams().getAway().getName();

		Integer homeTeamId = (match.getTeams().getHome() != null) ? match.getTeams().getHome().getId() : null;
		Integer awayTeamId = (match.getTeams().getAway() != null) ? match.getTeams().getAway().getId() : null;

		Set<String> uniqueTokens = new HashSet<>();
		if (homeTeamId != null)
			uniqueTokens.addAll(favService.getTokensByTeamId(homeTeamId));
		if (awayTeamId != null)
			uniqueTokens.addAll(favService.getTokensByTeamId(awayTeamId));

		List<String> allTokens = new ArrayList<>();//(uniqueTokens);
		allTokens.add("fXGtKFzNQcu9d8-OAA7FMV:APA91bG5D79xNUqfciYIm-C2iUI7aoK8Fn3yfAKBd2LoJlW86AYzSc2vx8ZQS8sNx-ARx8IHI6f7XUnwR-BPBv1orgVANuJ6rgxHeSAKrRP9gR-Nz7KVi_U");

		if (!allTokens.isEmpty()) {
			log.info("[MATCH_START] {} token'a başlangıç bildirimi gönderiliyor", allTokens.size());
			fcmService.sendNotificationStartedOfMatches(allTokens, title, body, id);
		}
	}

	public void handleMatchFinished(FixtureModel match) {
		log.info("[MATCH_FINISH] {} vs {} | Skor: {}-{}", match.getTeams().getHome().getName(),
				match.getTeams().getAway().getName(), match.getGoals().getHome(), match.getGoals().getAway());
		String homeTeam = match.getTeams().getHome().getName();
		String awayTeam = match.getTeams().getAway().getName();
		String id = match.getFixture().getId();
		int homeScore = match.getGoals().getHome();
		int awayScore = match.getGoals().getAway();
		Integer homeTeamId = (match.getTeams().getHome() != null) ? match.getTeams().getHome().getId() : null;
		Integer awayTeamId = (match.getTeams().getAway() != null) ? match.getTeams().getAway().getId() : null;

		String title = "The match has finished ⚽";
		String body = homeTeam + " " + homeScore + " - " + awayScore + " " + awayTeam;

		String dateString = java.time.ZonedDateTime.now(java.time.ZoneId.of("Europe/Istanbul"))
				.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd"));
		cacheManager.updateFinishedFixtureCache(match, dateString, "Europe/Istanbul");

		Set<String> uniqueTokens = new HashSet<>();
		if (homeTeamId != null)
			uniqueTokens.addAll(favService.getTokensByTeamId(homeTeamId));
		if (awayTeamId != null)
			uniqueTokens.addAll(favService.getTokensByTeamId(awayTeamId));

		List<String> allTokens = new ArrayList<>(uniqueTokens);

		if (!allTokens.isEmpty()) {
			fcmService.sendNotificationFinishedOfMatches(allTokens, title, body, id);
		}
	}

}