package com.APi.LiveScore.notification;

import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.APi.LiveScore.dto.FixturesListByDate;
import com.APi.LiveScore.model.fixturesModel.Lineups;
import com.APi.LiveScore.persistence.service.FavoriteService;
import com.APi.LiveScore.service.controllerService.FixtureService;

/**
 * Kadrolar açıklandığında favori takım takipçilerine bildirim gönderir.
 *
 * Kadrolar genelde maçtan 20-60 dk önce açıklanır. Bu sınıf 5 dakikada bir
 * bugünün maçlarına bakar; başlamasına 75 dk'dan az kalmış ve en az bir
 * takipçisi olan maçlar için kadroyu sorgular. Kadro geldiğinde bildirimi
 * bir kez gönderir ve o maçı bir daha sorgulamaz.
 */
@Component
public class LineupNotificationScheduler {

	private static final Logger log = LoggerFactory.getLogger(LineupNotificationScheduler.class);

	private static final long WINDOW_START_MIN = 75; // başlamaya 75 dk kala kontrole başla
	private static final long WINDOW_END_MIN = -10;  // başladıktan 10 dk sonrasına kadar dene

	private final Set<String> sentFixtures = ConcurrentHashMap.newKeySet();

	@Autowired
	@Qualifier("fixtureCacheManager")
	private CacheManager cacheManager;

	@Autowired
	private FixtureService fixtureService;

	@Autowired
	private FavoriteService favService;

	@Autowired
	private FirebaseMessagingService fcmService;

	@Scheduled(fixedRate = 5 * 60 * 1000, initialDelay = 60 * 1000)
	public void checkLineups() {
		String dateString = java.time.ZonedDateTime.now(java.time.ZoneId.of("Europe/Istanbul"))
				.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd"));

		Cache cache = cacheManager.getCache("fixturesByDate");
		if (cache == null) return;
		Cache.ValueWrapper wrapper = cache.get(dateString + "|Europe/Istanbul");
		if (wrapper == null) return;

		@SuppressWarnings("unchecked")
		List<FixturesListByDate> fixtures = (List<FixturesListByDate>) wrapper.get();
		if (fixtures == null) return;

		OffsetDateTime now = OffsetDateTime.now();

		for (FixturesListByDate fixture : fixtures) {
			try {
				processFixture(fixture, now);
			} catch (Exception e) {
				log.warn("[LINEUP] Maç {} işlenemedi: {}", fixture.getId(), e.getMessage());
			}
		}
	}

	private void processFixture(FixturesListByDate fixture, OffsetDateTime now) {
		String fixtureId = fixture.getId();
		if (fixtureId == null || sentFixtures.contains(fixtureId) || fixture.getDate() == null) return;

		String statu = fixture.getStatu();
		boolean notStarted = "NS".equals(statu) || "TBD".equals(statu);
		boolean justStarted = "1H".equals(statu);
		if (!notStarted && !justStarted) return;

		long minutesUntilKickoff = ChronoUnit.MINUTES.between(now, OffsetDateTime.parse(fixture.getDate()));
		if (minutesUntilKickoff > WINDOW_START_MIN || minutesUntilKickoff < WINDOW_END_MIN) return;

		// Önce takipçi var mı bak: yoksa API kotası harcama
		Set<String> tokens = new HashSet<>();
		if (fixture.getHomeTeamId() != null) tokens.addAll(favService.getTokensByTeamId(fixture.getHomeTeamId(), NotificationType.LINEUPS));
		if (fixture.getAwayTeamId() != null) tokens.addAll(favService.getTokensByTeamId(fixture.getAwayTeamId(), NotificationType.LINEUPS));
		if (tokens.isEmpty()) return;

		// Kadro dolu gelirse önbelleğe de girer, kullanıcı bildirime tıklayınca hızlı açılır
		List<Lineups> lineups = fixtureService.getLineupsByFixture(fixtureId);
		if (lineups == null || lineups.size() < 2) return;
		boolean ready = lineups.stream()
				.allMatch(l -> l.getStartXI() != null && !l.getStartXI().isEmpty());
		if (!ready) return;

		if (!sentFixtures.add(fixtureId)) return; // başka bir çalışma göndermiş

		String home = Objects.toString(fixture.getHomeClub(), "");
		String away = Objects.toString(fixture.getAwayClub(), "");
		String homeFormation = Objects.toString(lineups.get(0).getFormation(), "");
		String awayFormation = Objects.toString(lineups.get(1).getFormation(), "");

		Map<String, String> data = new HashMap<>();
		data.put("click_action", "FLUTTER_NOTIFICATION_CLICK");
		data.put("status", "done");
		data.put("screen", "MatchDetail");
		data.put("fixtureId", fixtureId);
		data.put("eventId", fixtureId + "_LINEUPS");
		data.put("title", "Kadrolar açıklandı 📋");
		data.put("body", home + " (" + homeFormation + ") - " + away + " (" + awayFormation + ")");
		if (fixture.getHomeLogo() != null) data.put("logo", fixture.getHomeLogo());
		// Dil-bağımsız alanlar
		data.put("type", "LINEUPS");
		data.put("home", home);
		data.put("away", away);
		data.put("homeFormation", homeFormation);
		data.put("awayFormation", awayFormation);

		log.info("[LINEUP] Maç {} kadro bildirimi {} token'a gönderiliyor", fixtureId, tokens.size());
		fcmService.sendMulticastNotification(new ArrayList<>(tokens), data);
	}

	@Scheduled(cron = "0 5 0 * * *", zone = "Europe/Istanbul")
	public void clearSent() {
		sentFixtures.clear();
	}
}
