package com.APi.LiveScore.notification;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.APi.LiveScore.model.fixturesModel.Events;
import com.APi.LiveScore.model.fixturesModel.FixtureModel;
import com.APi.LiveScore.persistence.service.FavoriteService;

@Component
public class FootballNotificationManager {

	// Maç id'sini ve son görülen event sayısını tutan basit bir cache
	private final Map<String, Integer> lastEventCountMap = new ConcurrentHashMap<>();
	@Autowired
	private FirebaseMessagingService fcmService;
	@Autowired
	private FavoriteService favService;

	public void processEvents(List<FixtureModel> currentFixtures) {
	    System.out.println("Processing " + currentFixtures.size() + " matches for notifications...");
	    
	    for (FixtureModel match : currentFixtures) {
	        String matchId = String.valueOf(match.getFixture().getId());
	        List<Events> events = match.getEvents();
	        int currentEventCount = (events != null) ? events.size() : 0;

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
	}

	private void handleNewEvent(FixtureModel match, Events event, String url) {
    // 1. Temel Değişkenler
    String eventType = (event.getType() != null) ? event.getType() : "Gelişme";
    String emoji = "📢";
    String title = "Maç Gelişmesi";
    String body = "";
    
    String playerName = (event.getPlayer() != null) ? event.getPlayer().getName() : "Bilinmeyen Oyuncu";
    String time = event.getTime().getElapsed() + (event.getTime().getElapsed()) + "'";
    
    String homeTeam = match.getTeams().getHome().getName();
    String awayTeam = match.getTeams().getAway().getName();
    Integer homeGoals = match.getGoals().getHome();
    Integer awayGoals = match.getGoals().getAway();

    // 2. Olay Tipine Göre Detaylı Özelleştirme
    switch (eventType) {
        case "Goal":
            title = homeTeam + " - " + awayTeam;
            body = homeGoals + "-" + awayGoals +" " + playerName +" " + time+"` ("+event.getDetail()+")";
            		
            break;

        case "Card":
            String detail = (event.getDetail() != null) ? event.getDetail() : "";
            boolean isYellow = detail.contains("Yellow");
            emoji = isYellow ? "🟨" : "🟥";
            title = isYellow ? "Red Card: " + playerName + " "+ time : "Yellow Card: " + playerName + " "+ time;
            body = String.format("🏁 %s %d - %d %s", 
                                 homeTeam, homeGoals, awayGoals, awayTeam);
            break;

        case "subst":
            emoji = "🔄";
            title = homeTeam +" "+ homeGoals + " - " + awayGoals + " " + awayTeam;
            // Giren ve çıkan oyuncu bilgisini alalım
            String playerOut = (event.getPlayer() != null) ? event.getPlayer().getName() : "?";
            String playerIn = (event.getAssist() != null) ? event.getAssist().getName() : "?";
            body = String.format("%s 🔼 In: %s\n🔽 Out: %s", 
                                time, playerIn, playerOut);
            break;

        case "Var":
            emoji = "🖥️";
            title = "VAR Kontrolü";
            String varDetail = (event.getDetail() != null) ? event.getDetail() : "Karar bekleniyor...";
            body = String.format("%s Olay: %s\n🏁 %s %s - %s %s", 
                                time, varDetail, homeTeam, homeGoals, awayGoals, awayTeam);
            break;
            
        default:
            body = String.format("%s (%s)\n🏁 %s %d - %d %s", 
                                time, eventType, homeTeam, homeGoals, awayGoals, awayTeam);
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
    if (playerId != null) uniqueTokens.addAll(favService.getTokensByPlayerId(playerId));
    if (homeTeamId != null) uniqueTokens.addAll(favService.getTokensByTeamId(homeTeamId));
    if (awayTeamId != null) uniqueTokens.addAll(favService.getTokensByTeamId(awayTeamId));

    List<String> allTokens = new ArrayList<>(uniqueTokens);
    
    if (!allTokens.isEmpty()) {
        fcmService.sendMulticastNotification(allTokens, title, body, url);
    }
}
}