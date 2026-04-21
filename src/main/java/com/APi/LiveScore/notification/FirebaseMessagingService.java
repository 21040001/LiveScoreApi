package com.APi.LiveScore.notification;

import java.util.List;

import org.springframework.stereotype.Service;

import com.google.firebase.messaging.BatchResponse;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.MulticastMessage;
import com.google.firebase.messaging.Notification;

@Service
public class FirebaseMessagingService {

    public void sendMulticastNotification(List<String> tokens, String title, String body, String url) {
        if (tokens.isEmpty()) return;

        // Bildirim içeriğini oluştur
        Notification notification = Notification.builder()
            .setTitle(title)
            .setImage(url)
            .setBody(body)
            .build();

        // Çoklu gönderim mesajı (Multicast)
        MulticastMessage message = MulticastMessage.builder()
            .addAllTokens(tokens)
            .setNotification(notification)
            .putData("image", url)
            .putData("click_action", "FLUTTER_NOTIFICATION_CLICK") // Opsiyonel: Tıklayınca ne olsun?
            .build();

        try {
            BatchResponse response = FirebaseMessaging.getInstance().sendEachForMulticast(message);
            System.out.println(response.getSuccessCount() + " mesaj başarıyla gönderildi.");
        } catch (FirebaseMessagingException e) {
            System.err.println("Mesaj gönderilirken hata: " + e.getMessage());
        }
    }
}
