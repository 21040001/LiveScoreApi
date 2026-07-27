package com.APi.LiveScore.notification;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.google.firebase.messaging.BatchResponse;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.MulticastMessage;
import com.google.firebase.messaging.Notification;

@Service
public class FirebaseMessagingService {
	
	private static final Logger log = LoggerFactory.getLogger(FootballNotificationManager.class);

	// FirebaseMessagingService.java
	@Async("multicastNotification")
	public void sendMulticastNotification(List<String> tokens, Map<String, String> data) {
	    if (tokens.isEmpty()) return;

	    // .setNotification(...) KULLANMIYORUZ!
	    // Tüm bilgileri (title, body, logo, fixtureId vs.) data haritasından alacak.
	    MulticastMessage message = MulticastMessage.builder()
	        .addAllTokens(tokens)
	        .putAllData(data)
	        .build();

	    try {
	        BatchResponse response = FirebaseMessaging.getInstance().sendEachForMulticast(message);
	        System.out.println(response.getSuccessCount() + " mesaj başarıyla gönderildi.");
	    } catch (FirebaseMessagingException e) {
	        System.err.println("Mesaj gönderilirken hata: " + e.getMessage());
	    }
	}
    
    @Async("startedOfMatches")
    public void sendNotificationStartedOfMatches(List<String> tokens, String title, String body,String id) {
        if (tokens.isEmpty()) return;
        
     // Bildirim tıklandığında uygulamanın açılması için gereken data ayarları
        Map<String, String> data = new HashMap<>();
        data.put("click_action", "FLUTTER_NOTIFICATION_CLICK"); // Geriye dönük uyumluluk için
        data.put("status", "done"); 
        data.put("screen", "MatchDetail");                                    // ✅ ekle
        data.put("fixtureId", id); // Opsiyonel: Uygulama içinde yönlendirme yapmak istersen

        // Çoklu gönderim mesajı (Multicast)
        MulticastMessage message = MulticastMessage.builder()
            .addAllTokens(tokens)
            .putAllData(data)
            .build();

        try {
            BatchResponse response = FirebaseMessaging.getInstance().sendEachForMulticast(message);
            System.out.println(response.getSuccessCount() + " mesaj başarıyla gönderildi.");
        } catch (FirebaseMessagingException e) {
            System.err.println("Mesaj gönderilirken hata: " + e.getMessage());
        }
    }
    
    @Async("finishedOfMatches")
    public void sendNotificationFinishedOfMatches(List<String> tokens, String title, String body, String id) {
        if (tokens.isEmpty()) return;
        
     // Bildirim tıklandığında uygulamanın açılması için gereken data ayarları
        Map<String, String> data = new HashMap<>();
        data.put("click_action", "FLUTTER_NOTIFICATION_CLICK"); // Geriye dönük uyumluluk için
        data.put("status", "done"); 
        data.put("screen", "MatchDetail");                                    // ✅ ekle
        data.put("fixtureId", id);// Opsiyonel: Uygulama içinde yönlendirme yapmak istersen

        // Çoklu gönderim mesajı (Multicast)
        MulticastMessage message = MulticastMessage.builder()
            .addAllTokens(tokens)
            .putAllData(data)
            .build();

        try {
            BatchResponse response = FirebaseMessaging.getInstance().sendEachForMulticast(message);
            System.out.println(response.getSuccessCount() + " mesaj başarıyla gönderildi.");
        } catch (FirebaseMessagingException e) {
            System.err.println("Mesaj gönderilirken hata: " + e.getMessage());
        }
    }
    
 // FirebaseMessagingService.java içine ekle

    @Async("upcomingMatchNotification")
    public void sendUpcomingMatchNotification(List<String> tokens, String title, String body, String id) {
        if (tokens.isEmpty()) return;

        Map<String, String> data = new HashMap<>();
        data.put("click_action", "FLUTTER_NOTIFICATION_CLICK");
        data.put("status", "done");
        data.put("screen", "MatchDetail");
        data.put("fixtureId", id);


        MulticastMessage message = MulticastMessage.builder()
                .addAllTokens(tokens)
                .putAllData(data)
                .build();

        try {
            BatchResponse response = FirebaseMessaging.getInstance().sendEachForMulticast(message);
            System.out.println("[Upcoming] " + response.getSuccessCount() + " bildirim gönderildi. fixtureId=" + id);
        } catch (FirebaseMessagingException e) {
            System.err.println("[Upcoming] Bildirim hatası: " + e.getMessage());
        }
    }
}
