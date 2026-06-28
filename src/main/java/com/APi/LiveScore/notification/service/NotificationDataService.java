package com.APi.LiveScore.notification.service;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.APi.LiveScore.model.fixturesModel.FixtureModel;
import com.APi.LiveScore.notification.FootballNotificationManager;
import com.APi.LiveScore.service.apiService.FixtureDataService;

@Service
public class NotificationDataService {
    
    @Autowired
    private FixtureDataService api;
    @Autowired
    private FootballNotificationManager processor;
    
    // 1. Metodu public yaptık.
    // 2. fixedRate yerine fixedDelay tercih edilebilir (İşlem bitmeden yenisi başlamasın diye).
   // @Scheduled(fixedDelay = 20000) 
    public void getAllLiveFixtures() {
        try {
            // .block(Duration.ofSeconds(10)) ekleyerek sonsuza kadar kilitlenmeyi önleyebilirsin.
            List<FixtureModel> fixtures = api.getAllLiveFixtures().block(); 
            
            if (fixtures != null && !fixtures.isEmpty()) {
                processor.processEvents(fixtures);
            }
        } catch (Exception e) {
            // Hatayı burada yakalayıp logla ki TaskUtils genel hata vermesin.
            System.err.println("Notification hatası: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
