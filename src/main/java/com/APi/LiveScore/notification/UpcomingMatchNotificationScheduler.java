package com.APi.LiveScore.notification;

import com.APi.LiveScore.dto.FixturesListByDate;
import com.APi.LiveScore.persistence.service.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class UpcomingMatchNotificationScheduler {

    // Key: fixtureId, Value: gönderilmiş bildirim tipleri ("300", "60")
    private final Map<String, Set<String>> sentNotifications = new ConcurrentHashMap<>();

    @Autowired
    @Qualifier("fixtureCacheManager")
    private CacheManager cacheManager;

    @Autowired
    private FirebaseMessagingService fcmService;

    @Autowired
    private FavoriteService favService;

    /**
     * Her 1 dakikada bir çalışır.
     * Bugünün cache'indeki maçları tarayarak 300 dk ve 60 dk bildirimlerini gönderir.
     */
    @Scheduled(fixedRate = 60000)
    public void checkUpcomingMatches() {
    	String dateString = java.time.ZonedDateTime.now(java.time.ZoneId.of("Europe/Istanbul"))
    	        .format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        String cacheKey = dateString + "|Europe/Istanbul";

        Cache cache = cacheManager.getCache("fixturesByDate");
        if (cache == null) return;

        Cache.ValueWrapper wrapper = cache.get(cacheKey);
        if (wrapper == null) return;

        @SuppressWarnings("unchecked")
        List<FixturesListByDate> fixtures = (List<FixturesListByDate>) wrapper.get();
        if (fixtures == null) return;

        OffsetDateTime now = OffsetDateTime.now();

        for (FixturesListByDate fixture : fixtures) {
            // Sadece başlamamış maçları kontrol et
            String statu = fixture.getStatu();
            if (statu == null || (!statu.equals("NS") && !statu.equals("TBD"))) {
                continue;
            }

            if (fixture.getDate() == null) continue;

            OffsetDateTime kickoff;
            try {
                kickoff = OffsetDateTime.parse(fixture.getDate());
            } catch (Exception e) {
                System.err.println("Tarih parse hatası: " + fixture.getDate());
                continue;
            }

            long minutesUntilKickoff = ChronoUnit.MINUTES.between(now, kickoff);

            String fixtureId = fixture.getId();

            // 300 dakika bildirimi (295-305 dk arası tolerans)
            if (minutesUntilKickoff >= 25 && minutesUntilKickoff <= 35) {
                if (markAsSent(fixtureId, "30")) {
                    sendUpcomingNotification(fixture, 30);
                }
            }

            // 60 dakika bildirimi (55-65 dk arası tolerans)
            if (minutesUntilKickoff >= 55 && minutesUntilKickoff <= 65) {
                if (markAsSent(fixtureId, "60")) {
                    sendUpcomingNotification(fixture, 60);
                }
            }
        }
    }

    /**
     * Bildirimi daha önce gönderdik mi?
     * @return true → ilk kez gönderiliyor (gönder), false → zaten gönderildi (atlat)
     */
    private boolean markAsSent(String fixtureId, String type) {
        Set<String> types = sentNotifications.computeIfAbsent(fixtureId,
                k -> Collections.newSetFromMap(new ConcurrentHashMap<>()));
        return types.add(type); // add() false dönerse zaten vardı
    }

    private void sendUpcomingNotification(FixturesListByDate fixture, int minutesBefore) {
        String fixtureId = fixture.getId();
        String homeTeam = fixture.getHomeClub();
        String awayTeam = fixture.getAwayClub();

        String title;
        String body = homeTeam + " - " + awayTeam;

        if (minutesBefore == 60) {
            title = "1 hour to kickoff! ⚽";
        } else {
            title = "5 hours to kickoff! ⚽";
        }

        Integer homeTeamId = fixture.getHomeTeamId();
        Integer awayTeamId = fixture.getAwayTeamId();

        Set<String> uniqueTokens = new HashSet<>();
        if (homeTeamId != null) uniqueTokens.addAll(favService.getTokensByTeamId(homeTeamId, NotificationType.UPCOMING));
        if (awayTeamId != null) uniqueTokens.addAll(favService.getTokensByTeamId(awayTeamId, NotificationType.UPCOMING));

        List<String> allTokens = new ArrayList<>(uniqueTokens);
        
        if (!allTokens.isEmpty()) {
        	 Map<String, String> extra = new HashMap<>();
             extra.put("type", "UPCOMING");
             extra.put("home", homeTeam);
             extra.put("away", awayTeam);
             extra.put("minutesBefore", String.valueOf(minutesBefore));
             fcmService.sendUpcomingMatchNotification(allTokens, title, body, fixtureId, extra);
        }
    }

    /**
     * Gün değişiminde eski bildirimleri temizle (isteğe bağlı, memory sızıntısını önler).
     * Her gece 00:05'te çalışır.
     */
    @Scheduled(cron = "0 5 0 * * *", zone = "Europe/Istanbul")
    public void clearSentNotifications() {
        sentNotifications.clear();
        System.out.println("Upcoming match notification cache temizlendi.");
    }
}