package com.APi.LiveScore.notification;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.google.firebase.messaging.AndroidConfig;
import com.google.firebase.messaging.AndroidConfig.Priority;
import com.google.firebase.messaging.BatchResponse;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.MulticastMessage;

@Service
public class FirebaseMessagingService {

	private static final Logger log = LoggerFactory.getLogger(FirebaseMessagingService.class);

	@Async("multicastNotification")
	public void sendMulticastNotification(List<String> tokens, Map<String, String> data) {
		if (tokens == null || tokens.isEmpty()) return;

		MulticastMessage message = MulticastMessage.builder()
				.addAllTokens(tokens)
				.putAllData(data)
				.setAndroidConfig(AndroidConfig.builder().setPriority(Priority.HIGH).build())
				.build();

		try {
			BatchResponse response = FirebaseMessaging.getInstance().sendEachForMulticast(message);
			log.info("[FCM] Data notification gönderildi. Başarılı: {}, Başarısız: {}",
					response.getSuccessCount(), response.getFailureCount());
		} catch (FirebaseMessagingException e) {
			log.error("[FCM] Data notification hatası: ", e);
		}
	}

	/** Ortak alanlar + dil-bağımsız ekstra alanlar (FCM null değer kabul etmez, boş string yapıyoruz) */
	private Map<String, String> buildData(String id, String title, String body, String eventId, Map<String, String> extra) {
		Map<String, String> data = new HashMap<>();
		data.put("click_action", "FLUTTER_NOTIFICATION_CLICK");
		data.put("status", "done");
		data.put("screen", "MatchDetail");
		data.put("fixtureId", id);
		data.put("title", title);   // eski uygulama sürümleri için
		data.put("body", body);     // eski uygulama sürümleri için
		data.put("eventId", eventId);
		if (extra != null) extra.forEach((k, v) -> data.put(k, v == null ? "" : v));
		return data;
	}

	@Async("startedOfMatches")
	public void sendNotificationStartedOfMatches(List<String> tokens, String title, String body, String id, Map<String, String> extra) {
		if (tokens == null || tokens.isEmpty()) return;
		sendMulticastNotification(tokens, buildData(id, title, body, id + "_START", extra));
	}

	@Async("finishedOfMatches")
	public void sendNotificationFinishedOfMatches(List<String> tokens, String title, String body, String id, Map<String, String> extra) {
		if (tokens == null || tokens.isEmpty()) return;
		sendMulticastNotification(tokens, buildData(id, title, body, id + "_FINISH", extra));
	}

	@Async("upcomingMatchNotification")
	public void sendUpcomingMatchNotification(List<String> tokens, String title, String body, String id, Map<String, String> extra) {
		if (tokens == null || tokens.isEmpty()) return;
		sendMulticastNotification(tokens, buildData(id, title, body, id + "_UPCOMING", extra));
	}
}