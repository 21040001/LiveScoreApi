package com.APi.LiveScore.notification;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/test")
public class NotificationTestController {

    private final FirebaseMessagingService fcmService;

    public NotificationTestController(FirebaseMessagingService fcmService) {
        this.fcmService = fcmService;
    }

    @GetMapping("/send-push")
    public String testPush(@RequestParam String token) {
        List<String> tokens = List.of(token);
        String title = "Test Bildirimi 🚀";
        String body = "Selam Abdullah, sistem tıkır tıkır çalışıyor!";
        
        fcmService.sendMulticastNotification(tokens, title, body);
        
        return "Bildirim " + token + " adresine gönderildi. Telefonunu kontrol et!";
    }
}
