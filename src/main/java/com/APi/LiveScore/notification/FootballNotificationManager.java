package com.APi.LiveScore.notification;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.apache.tomcat.util.http.parser.TE;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.APi.LiveScore.model.fixturesModel.Events;
import com.APi.LiveScore.model.fixturesModel.FixtureModel;
import com.APi.LiveScore.persistence.service.FavoriteService;
import com.APi.LiveScore.utils.CacheManagerUtils;

@Component
public class FootballNotificationManager {

	// Maç id'sini ve son görülen event sayısını tutan basit bir cache
	private final Map<String, Integer> lastEventCountMap = new ConcurrentHashMap<>();
	@Autowired
	private FirebaseMessagingService fcmService;
	@Autowired
	private FavoriteService favService;
	@Autowired
	private CacheManagerUtils cacheManager;

	/*public void processEvents(List<FixtureModel> currentFixtures) {
		System.out.println("Processing " + currentFixtures.size() + " matches for notifications...");

		for (FixtureModel match : currentFixtures) {
			String matchId = String.valueOf(match.getFixture().getId());
			List<Events> events = match.getEvents();
			int currentEventCount = (events != null) ? events.size() : 0;
			
			cacheManager.updateFixtureCache(match);

			// 1. Eğer hiç event yoksa bu maçı atla (Hatanın ana çözümü burası)
			if (currentEventCount == 0) {
				lastEventCountMap.put(matchId, 0);
				continue;
			}

			// 2. Cache kontrolü: Bu maçı daha önce gördük mü?
			Integer previousCount = lastEventCountMap.get(matchId);

			// Eğer maç ilk defa listeye girdiyse veya yeni bir event eklendiyse
			if (previousCount == null || currentEventCount > previousCount) {

				// Son eklenen eventi al (Artık currentEventCount 0 olamaz, güvenli)
				Events lastEvent = events.get(currentEventCount - 1);

				// 3. Bildirimi tetikle
				handleNewEvent(match, lastEvent, match.getTeams().getHome().getLogo());
			}

			// 4. Durumu güncelle
			lastEventCountMap.put(matchId, currentEventCount);
		}

		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		String dateString = sdf.format(new Date());
		cacheManager.updateFixturesCache(currentFixtures, dateString, "Europe/Istanbul");
	}*/
	
	public void processEvents(List<FixtureModel> currentFixtures) {
	    System.out.println("Processing " + currentFixtures.size() + " matches for notifications...");

	    for (FixtureModel match : currentFixtures) {
	        String matchId = String.valueOf(match.getFixture().getId());
	        List<Events> events = match.getEvents();
	        int currentEventCount = (events != null) ? events.size() : 0;
	        
	        cacheManager.updateFixtureCache(match);

	        // Cache kontrolü: Bu maçı daha önce gördük mü?
	        Integer previousCount = lastEventCountMap.get(matchId);

	        // --- YENİ MAÇ KONTROLÜ (Maç Başladı Bildirimi) ---
	        if (previousCount == null) {
	            // Eğer maç sistemde yoksa, "Yeni Maç Başladı" bildirimi tetiklenebilir
	            handleMatchStart(match); 
	            
	            // İlk girişte event varsa onları kaçırmamak için count'u 0 olarak başlatıyoruz 
	            // Böylece bir sonraki satır (currentEventCount > 0) çalışacak.
	            previousCount = 0;
	        }

	        // --- EVENT KONTROLÜ ---
	        if (currentEventCount > previousCount) {
	            // Yeni eklenen eventleri al (Birden fazla event aynı anda gelmiş olabilir)
	            for (int i = previousCount; i < currentEventCount; i++) {
	                Events newEvent = events.get(i);
	                handleNewEvent(match, newEvent, match.getTeams().getHome().getLogo());
	            }
	        }

	        // Durumu her zaman güncelle
	        lastEventCountMap.put(matchId, currentEventCount);
	    }

	    // Tarih bazlı cache güncelleme
	    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
	    String dateString = sdf.format(new Date());
	    cacheManager.updateFixturesCache(currentFixtures, dateString, "Europe/Istanbul");
	}

	private void handleNewEvent(FixtureModel match, Events event, String url) {
		// 1. Temel Değişkenler
		String eventType = (event.getType() != null) ? event.getType() : "Gelişme";
		String title = "Maç Gelişmesi";
		String body = "";

		String playerName = (event.getPlayer() != null) ? event.getPlayer().getName() : "Bilinmeyen Oyuncu";
		String time = (event.getTime().getElapsed()) + "'";

		String homeTeam = match.getTeams().getHome().getName();
		String awayTeam = match.getTeams().getAway().getName();
		Integer homeGoals = match.getGoals().getHome();
		Integer awayGoals = match.getGoals().getAway();

		// 2. Olay Tipine Göre Detaylı Özelleştirme
		switch (eventType) {
		case "Goal":
			title = homeTeam + " - " + awayTeam;
			body = homeGoals + "-" + awayGoals + " " + playerName + " " + time + " (" + event.getDetail() + ")";

			break;

		case "Card":
			String detail = (event.getDetail() != null) ? event.getDetail() : "";
			boolean isYellow = detail.contains("Yellow");
			title = isYellow ? "Yellow Card: " + playerName + " " + time : "Red Card: " + playerName + " " + time;
			body = String.format("🏁 %s %d - %d %s", homeTeam, homeGoals, awayGoals, awayTeam);
			break;

		case "subst":

			return;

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

		// 3. ID ve Token İşlemleri (Mevcut mantığınla devam ediyor)
		Integer playerId = null;
		if (event.getPlayer() != null && event.getPlayer().getId() != null) {
			try {
				playerId = Integer.valueOf(String.valueOf(event.getPlayer().getId()));
			} catch (NumberFormatException e) {
				System.err.println("Player ID hatası: " + event.getPlayer().getId());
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

		List<String> allTokens = new ArrayList<>(uniqueTokens);
		//allTokens.add("fNEkCE_CToqdok7WTxE9dQ:APA91bG2-tuGBL2VQJQqs3rqSKOwZ-eiLsxENaraVKngwMWvhoKD9sxtBXyFfdKlwRg2-8b8M4HcbYgQJNd_QuH5YlbKSdJprM7JkWPtqWCA1XTQzyECW5g");

		if (!allTokens.isEmpty()) {
			fcmService.sendMulticastNotification(allTokens, title, body, url);
		}
	}

	
	// Yeni eklenen maçlar için yardımcı fonksiyon
	private void handleMatchStart(FixtureModel match) {
	    System.out.println("Yeni maç tespit edildi: " + match.getTeams().getHome().getName() + " vs " + match.getTeams().getAway().getName());
	    
	    String title = "The match has started";
	    String body = match.getTeams().getHome().getName() + " - " + match.getTeams().getAway().getName();
		
		Integer homeTeamId = (match.getTeams().getHome() != null) ? match.getTeams().getHome().getId() : null;
		Integer awayTeamId = (match.getTeams().getAway() != null) ? match.getTeams().getAway().getId() : null;
		
		Set<String> uniqueTokens = new HashSet<>();
		if (homeTeamId != null)
			uniqueTokens.addAll(favService.getTokensByTeamId(homeTeamId));
		if (awayTeamId != null)
			uniqueTokens.addAll(favService.getTokensByTeamId(awayTeamId));

		List<String> allTokens = new ArrayList<>(uniqueTokens);
		
		if (!allTokens.isEmpty()) {
			fcmService.sendNotificationStartedOfMatches(allTokens, title, body);
		}
	}
	

}