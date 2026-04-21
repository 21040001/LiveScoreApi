package com.APi.LiveScore.notification;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

import com.APi.LiveScore.model.fixturesModel.Events;
import com.APi.LiveScore.model.fixturesModel.FixtureModel;
import com.APi.LiveScore.persistence.service.FavoriteService;

@Component
public class FootballNotificationManager {

	// Maç id'sini ve son görülen event sayısını tutan basit bir cache
	private final Map<String, Integer> lastEventCountMap = new ConcurrentHashMap<>();

	private final FirebaseMessagingService fcmService = new FirebaseMessagingService();
	
	private final FavoriteService favService = new FavoriteService();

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
	        }else {
	        	handleNewEvent(match, events.getFirst(), match.getTeams().getHome().getLogo());
	        }

	        // 4. Durumu güncelle
	        lastEventCountMap.put(matchId, currentEventCount);
	    }
	}

	private void handleNewEvent(FixtureModel match, Events event, String url) {
		System.out.println("Yeni event: " + event.getType() + " - " + event.getPlayer().getName());
		String playerName = (event.getPlayer() != null && event.getPlayer().getName() != null)
				? event.getPlayer().getName()
				: "";
		String body = event.getType() + ": " + playerName + " (" + event.getTime().getElapsed() + "')";

		// 4. Bu takımları favorileyen kullanıcıları bul ve bildirimi gönder
		List<String> tokens = new java.util.ArrayList<>();
		tokens.add("fbd_nROLTZONr5eFsR_g3Z:APA91bHTAy1WRzYXH8Sok0QUxNj1npPyZo9LWzyj0dYewN9kiWnJdSqtIMfTsPRz5xA9w5BM3DMpGuU5c86Esv1xrgGZrIwUSg-nAV7-IcmMWDZ9C2AAWLw");
		fcmService.sendMulticastNotification(tokens, playerName, body, url);
	}
}