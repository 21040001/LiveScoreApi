package com.APi.LiveScore.notification.service;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.APi.LiveScore.config.ApiQuotaGuard;
import com.APi.LiveScore.model.fixturesModel.FixtureModel;
import com.APi.LiveScore.notification.FootballNotificationManager;
import com.APi.LiveScore.service.apiService.FixtureDataService;

@Service
public class NotificationDataService {

    private static final Logger log = LoggerFactory.getLogger(NotificationDataService.class);

    @Autowired
    private FixtureDataService api;
    @Autowired
    private FootballNotificationManager processor;
    @Autowired
    private ApiQuotaGuard quota;
    
    // 1. Metodu public yaptık.
    // 2. fixedRate yerine fixedDelay tercih edilebilir (İşlem bitmeden yenisi başlamasın diye).
    @Scheduled(fixedDelay = 20000)
    public void getAllLiveFixtures() {
        // Ücretsiz planda (API_PAID=false) 20 sn'de bir tarama günde ~4300 istek demek:
        // kapalı ya da FREE_LIVE_POLL_MINUTES aralığında ve kotada pay varsa çalışır
        if (!quota.allowLivePoll()) return;
        log.info("[SCHEDULER] Live fixtures fetch başladı");
        try {
            List<FixtureModel> fixtures = api.getAllLiveFixtures().block();

            if (fixtures == null) {
                log.warn("[SCHEDULER] API'den null döndü");
                return;
            }
            if (fixtures.isEmpty()) {
                log.info("[SCHEDULER] Şu an canlı maç yok");
                return;
            }
            log.info("[SCHEDULER] {} canlı maç bulundu, işleniyor...", fixtures.size());
            processor.processEvents(fixtures);
        } catch (Exception e) {
            log.error("[SCHEDULER] Live fixtures fetch hatası: {}", e.getMessage(), e);
        }
    }
}
