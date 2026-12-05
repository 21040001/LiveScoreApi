package com.APi.LiveScore.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.APi.LiveScore.config.ApiQuotaGuard;

/** API-Football kota durumu: plan, bugün kullanılan, kalan, sıfırlanma zamanı */
@RestController
public class ApiUsageController {

    @Autowired
    private ApiQuotaGuard quota;

    @GetMapping("/api-usage")
    public Map<String, Object> usage() {
        return quota.status();
    }
}
