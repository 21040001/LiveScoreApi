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
    // 1. Olay tipine göre emoji ve başlık belirleme
    String eventType = (event.getType() != null) ? event.getType() : "Gelişme";
    String emoji = "📢";
    String title = "Maç Gelişmesi";

 // 2. Oyuncu ismini güvenli al
    String playerName = (event.getPlayer() != null && event.getPlayer().getName() != null)
            ? event.getPlayer().getName()
            : "";
    
    // Olay tipine göre özelleştirme
    switch (eventType) {
        case "Goal":
            emoji = "⚽";
            title = "GOOOOOL! " + playerName;
            break;
        case "Card":
            String detail = (event.getDetail() != null) ? event.getDetail() : "";
            emoji = detail.contains("Yellow") ? "🟨" : "🟥";
            title = detail.contains("Yellow") ? "Sarı Kart" : "Kırmızı Kart!";
            break;
        case "subst":
            emoji = "🔄";
            title = "Oyuncu Değişikliği";
            break;
        case "Var":
            emoji = "🖥️";
            title = "VAR Kontrolü";
            break;
    }

    

    // 3. Skor ve Takım Bilgisi
    String homeTeam = match.getTeams().getHome().getName();
    String awayTeam = match.getTeams().getAway().getName();
    Integer homeGoals = match.getGoals().getHome();
    Integer awayGoals = match.getGoals().getAway();
    String time = event.getTime().getElapsed() + "'";

    // 4. Gövde Metni (Daha estetik bir dizilim)
    // Örn: ⚽ Goal: Kerem Aktürkoğlu (45')
    //      🏁 Galatasaray 1 - 0 Fenerbahçe
    String body = String.format("(%s)\n🏁 %s %d - %d %s", 
                     time, homeTeam, homeGoals, awayGoals, awayTeam);

    // --- ID ve Token işlemleri (Senin mevcut mantığın) ---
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
    // Test Token
    //allTokens.add("fbd_nROLTZONr5eFsR_g3Z:APA91bHTAy1WRzYXH8Sok0QUxNj1npPyZo9LWzyj0dYewN9kiWnJdSqtIMfTsPRz5xA9w5BM3DMpGuU5c86Esv1xrgGZrIwUSg-nAV7-IcmMWDZ9C2AAWLw");
    
    if (!allTokens.isEmpty()) {
        fcmService.sendMulticastNotification(allTokens, emoji + " " + title, body, url);
    }
}
}