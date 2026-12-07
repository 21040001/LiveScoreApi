package com.APi.LiveScore.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Yönetici uç noktalarını korur. Bu adresler mobil uygulama tarafından kullanılmaz;
 * sadece "X-Admin-Token" başlığında ADMIN_TOKEN ortam değişkeninin değeri gönderilirse çalışır.
 *
 *  - /favorites/all            → tüm kullanıcıların kayıtları
 *  - /favorites/tokens/**      → kullanıcıların bildirim token'ları
 *  - /favorites/seed/**        → API-Football'dan toplu oyuncu çekme (kotayı bitirir)
 *  - /league/persistance/**    → ligleri API'den veritabanına toplu aktarma
 *  - /fixtures/dashbord        → kullanılmayan test adresi
 *
 * ADMIN_TOKEN tanımlı değilse bu adresler tamamen kapalıdır (güvenli varsayılan).
 * Örnek: curl -X POST -H "X-Admin-Token: GİZLİ_DEĞER" https://.../favorites/seed/players
 */
@Component
public class AdminTokenFilter implements Filter {

    private static final Logger log = LoggerFactory.getLogger(AdminTokenFilter.class);
    private static final String HEADER = "X-Admin-Token";

    private static final List<String> EXACT = List.of("/favorites/all", "/fixtures/dashbord");
    private static final List<String> PREFIXES = List.of("/favorites/tokens/", "/favorites/seed/", "/league/persistance/");

    private final byte[] token;

    public AdminTokenFilter(@Value("${ADMIN_TOKEN:}") String adminToken) {
        String t = adminToken == null ? "" : adminToken.trim();
        this.token = t.getBytes(StandardCharsets.UTF_8);
        if (t.isEmpty()) {
            log.info("[ADMIN] ADMIN_TOKEN tanımlı değil: yönetici uç noktaları kapalı");
        } else if (t.length() < 24) {
            log.warn("[ADMIN] ADMIN_TOKEN çok kısa ({} karakter); en az 24 karakterlik rastgele bir değer kullanın", t.length());
        }
    }

    static boolean isProtected(String path) {
        if (path == null) return false;
        int semi = path.indexOf(';');
        if (semi >= 0) path = path.substring(0, semi);
        path = path.replaceAll("/{2,}", "/");
        String p = path.length() > 1 && path.endsWith("/") ? path.substring(0, path.length() - 1) : path;
        p = p.toLowerCase();
        if (EXACT.contains(p)) return true;
        for (String prefix : PREFIXES) {
            if (p.startsWith(prefix) || (p + "/").equals(prefix)) return true;
        }
        return false;
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        // getServletPath: çözülmüş ve normalize edilmiş yol (%61, ;param, /./ gibi hilelerle atlatılamaz)
        String path = request.getServletPath() + (request.getPathInfo() == null ? "" : request.getPathInfo());

        if (!isProtected(path) || "OPTIONS".equalsIgnoreCase(request.getMethod())) {
            chain.doFilter(req, res);
            return;
        }

        String given = request.getHeader(HEADER);
        boolean ok = token.length > 0 && given != null
                && MessageDigest.isEqual(token, given.trim().getBytes(StandardCharsets.UTF_8));
        if (ok) {
            chain.doFilter(req, res);
            return;
        }

        log.warn("[ADMIN] Yetkisiz istek reddedildi: {} {} ({})", request.getMethod(), path, request.getRemoteAddr());
        HttpServletResponse response = (HttpServletResponse) res;
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json");
        response.getWriter().write("{\"error\":\"forbidden\"}");
    }
}
