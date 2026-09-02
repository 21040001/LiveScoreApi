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
	        .setAndroidConfig(AndroidConfig.builder()
	            .setPriority(Priority.HIGH)
	            .build())
	        .build();

	    try {
	        BatchResponse response = FirebaseMessaging.getInstance().sendEachForMulticast(message);
	        log.info("[FCM] Data notification gönderildi. Başarılı: {}, Başarısız: {}", 
	        		response.getSuccessCount(), response.getFailureCount());
	    } catch (FirebaseMessagingException e) {
	        log.error("[FCM] Data notification hatası: ", e);
	    }
	}
    
    @Async("startedOfMatches")
    public void sendNotificationStartedOfMatches(List<String> tokens, String title, String body, String id) {
        if (tokens == null || tokens.isEmpty()) return;
        
        Map<String, String> data = new HashMap<>();
        data.put("click_action", "FLUTTER_NOTIFICATION_CLICK");
        data.put("status", "done"); 
        data.put("screen", "MatchDetail");
        data.put("fixtureId", id);
        data.put("title", title);
        data.put("body", body);
        data.put("eventId", id + "_START");

        sendMulticastNotification(tokens, data);
    }
    
    @Async("finishedOfMatches")
    public void sendNotificationFinishedOfMatches(List<String> tokens, String title, String body, String id) {
        if (tokens == null || tokens.isEmpty()) return;
        
        Map<String, String> data = new HashMap<>();
        data.put("click_action", "FLUTTER_NOTIFICATION_CLICK");
        data.put("status", "done"); 
        data.put("screen", "MatchDetail");
        data.put("fixtureId", id);
        data.put("title", title);
        data.put("body", body);
        data.put("eventId", id + "_FINISH");

        sendMulticastNotification(tokens, data);
    }

    @Async("upcomingMatchNotification")
    public void sendUpcomingMatchNotification(List<String> tokens, String title, String body, String id) {
        if (tokens == null || tokens.isEmpty()) return;

        Map<String, String> data = new HashMap<>();
        data.put("click_action", "FLUTTER_NOTIFICATION_CLICK");
        data.put("status", "done");
        data.put("screen", "MatchDetail");
        data.put("fixtureId", id);
        data.put("title", title);
        data.put("body", body);
        data.put("eventId", id + "_UPCOMING");

        sendMulticastNotification(tokens, data);
    }
}