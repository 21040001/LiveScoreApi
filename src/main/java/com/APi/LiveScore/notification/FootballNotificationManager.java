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
			int currentEventCount = match.getEvents() != null ? match.getEvents().size() : 0;

			// 1. Bu maç daha önce kaydedilmiş mi ve yeni event var mı?
			if (lastEventCountMap.containsKey(matchId)) {
				int previousCount = lastEventCountMap.get(matchId);

				if (currentEventCount > previousCount) {
					// YENİ OLAY VAR!
					// Son eklenen eventleri al (örneğin son 1 tane)
					Events lastEvent = match.getEvents().get(currentEventCount - 1);

					// 2. Bildirimi tetikle
					handleNewEvent(match, lastEvent);
				}
				
			}

			// 3. Durumu güncelle
			lastEventCountMap.put(matchId, currentEventCount);
		}
	}

	private void handleNewEvent(FixtureModel match, Events event) {
		System.out.println("Yeni event: " + event.getType() + " - " + event.getPlayer().getName());
		String playerName = (event.getPlayer() != null && event.getPlayer().getName() != null)
				? event.getPlayer().getName()
				: "";
		String body = event.getType() + ": " + playerName + " (" + event.getTime().getElapsed() + "')";

		// 4. Bu takımları favorileyen kullanıcıları bul ve bildirimi gönder
		List<String> tokens = new java.util.ArrayList<>();
		tokens.add("c5VEOgNhSzmbOpHliz9cY2:APA91bGt1bDzz2ORJ0jdfbCPLa398q-ZEXecSCgAkyDHxNy2BihbqfoaT_JHXIpHee2OERTk38QY6A51q-yVlwdlJ0IYOrBvzKZtwXZUvR2qqokrQwnB6_s");
		fcmService.sendMulticastNotification(tokens, playerName, body);
	}
}