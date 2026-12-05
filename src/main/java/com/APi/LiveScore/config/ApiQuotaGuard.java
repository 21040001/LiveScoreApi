package com.APi.LiveScore.config;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.util.UriComponentsBuilder;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import reactor.core.publisher.Mono;

/**
 * API-Football istek kotası koruyucusu.
 *
 * Ortam değişkeni API_PAID ile iki modda çalışır:
 *
 *  - API_PAID=true  (ücretli plan): her şey eskisi gibi çalışır, sadece kullanılan istek sayısı
 *    /api-usage adresinde gösterilir.
 *
 *  - API_PAID=false (ücretsiz plan, günde 100 istek): varsayılan mod.
 *      1. API-Football'a giden her yanıt burada saklanır ve türüne göre uzun süre tekrar kullanılır
 *         (ör. puan durumu 6 saat, takım/oyuncu bilgisi 7 gün). Aynı adres tekrar istenirse
 *         API'ye hiç gidilmez, kota harcanmaz.
 *      2. Günlük sayaç (API-Football'un sıfırladığı saate göre, UTC 00:00) limite yaklaşınca
 *         yeni istek gönderilmez; varsa eski (bayat) yanıt, yoksa boş yanıt döner.
 *         Sunucu çökmez, uygulama "veri yok" gösterir.
 *      3. Canlı maç tarayıcısı (bildirimler için 20 saniyede bir çalışan) kapanır ya da
 *         FREE_LIVE_POLL_MINUTES ile seyrekleşir; kullanıcı isteklerine pay bırakır.
 *
 * Sayaç, API-Football'un döndürdüğü x-ratelimit-requests-remaining başlığıyla her yanıtta
 * eşitlenir; böylece sunucu yeniden başlasa da (Render uyuyup uyanınca) gerçek sayı bilinir.
 */
@Component
public class ApiQuotaGuard {

    private static final Logger log = LoggerFactory.getLogger(ApiQuotaGuard.class);
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final String EMPTY_RESPONSE =
            "{\"get\":\"\",\"parameters\":[],\"errors\":[],\"results\":0,\"paging\":{\"current\":1,\"total\":1},\"response\":[]}";

    private final boolean paid;
    private final int dailyLimit;
    private final int safetyMargin;
    private final int backgroundReserve;
    private final int livePollMinutes;
    private final long cacheMaxBytes;

    /* ───── Günlük sayaç ───── */
    private LocalDate day = todayUtc();
    private int used = 0;
    private Integer headerLimit = null;

    /* ───── İstatistik ───── */
    private final AtomicLong hits = new AtomicLong();
    private final AtomicLong misses = new AtomicLong();
    private final AtomicLong staleServed = new AtomicLong();
    private final AtomicLong blocked = new AtomicLong();
    private volatile long lastLivePoll = 0;

    /* ───── Yanıt deposu (LRU, bayt sınırlı) ───── */
    private record Entry(byte[] body, long storedAt, boolean empty) {}
    private final LinkedHashMap<String, Entry> store = new LinkedHashMap<>(256, 0.75f, true);
    private long storeBytes = 0;

    public ApiQuotaGuard(
            @Value("${API_PAID:false}") boolean paid,
            @Value("${API_DAILY_LIMIT:100}") int dailyLimit,
            @Value("${API_SAFETY_MARGIN:3}") int safetyMargin,
            @Value("${API_BACKGROUND_RESERVE:40}") int backgroundReserve,
            @Value("${FREE_LIVE_POLL_MINUTES:0}") int livePollMinutes,
            @Value("${FREE_CACHE_MB:24}") int cacheMb) {
        this.paid = paid;
        this.dailyLimit = Math.max(1, dailyLimit);
        this.safetyMargin = Math.max(0, safetyMargin);
        this.backgroundReserve = Math.max(0, backgroundReserve);
        this.livePollMinutes = Math.max(0, livePollMinutes);
        this.cacheMaxBytes = Math.max(4, cacheMb) * 1024L * 1024L;
        log.info("[QUOTA] Mod: {} | günlük limit: {} | canlı tarama: {}",
                paid ? "ÜCRETLİ (sınırsız)" : "ÜCRETSİZ",
                paid ? "-" : String.valueOf(this.dailyLimit),
                paid ? "20 sn" : (this.livePollMinutes == 0 ? "KAPALI" : this.livePollMinutes + " dk"));
    }

    public boolean isPaid() {
        return paid;
    }

    /* ═════════════════════ WebClient filtresi ═════════════════════ */

    public ExchangeFilterFunction filter() {
        return (request, next) -> {
            if (paid) {
                return next.exchange(request).doOnNext(this::syncFromHeaders);
            }

            URI uri = request.url();
            String key = uri.toString();
            Entry cached = get(key);
            long ttl = ttlMillis(uri);

            // Boş sonuçlar (ör. henüz açıklanmamış kadro) en fazla 20 dk saklanır
            if (cached != null && cached.empty()) ttl = Math.min(ttl, 20 * MIN);
            if (cached != null && System.currentTimeMillis() - cached.storedAt() < ttl) {
                hits.incrementAndGet();
                return Mono.just(toResponse(cached.body(), "HIT"));
            }

            if (!tryReserve()) {
                blocked.incrementAndGet();
                if (cached != null) {
                    staleServed.incrementAndGet();
                    log.warn("[QUOTA] Günlük kota doldu, eski yanıt kullanılıyor: {}", uri.getPath());
                    return Mono.just(toResponse(cached.body(), "STALE"));
                }
                log.warn("[QUOTA] Günlük kota doldu, boş yanıt dönüyor: {}", key);
                return Mono.just(toResponse(EMPTY_RESPONSE.getBytes(StandardCharsets.UTF_8), "BLOCKED"));
            }

            misses.incrementAndGet();
            return next.exchange(request)
                    .flatMap(resp -> {
                        syncFromHeaders(resp);
                        if (!resp.statusCode().is2xxSuccessful()) {
                            if (cached != null) {
                                return resp.releaseBody().thenReturn(stale(cached));
                            }
                            return Mono.just(resp);
                        }
                        return resp.bodyToMono(byte[].class)
                                .defaultIfEmpty(new byte[0])
                                .map(body -> {
                                    String problem = apiError(body);
                                    if (problem == null) {
                                        put(key, body);
                                    } else if (isQuotaError(problem)) {
                                        markExhausted();
                                        log.warn("[QUOTA] API-Football günlük kotanın dolduğunu bildirdi: {}", problem);
                                        if (cached != null) return stale(cached);
                                    } else {
                                        log.warn("[QUOTA] API hata döndürdü ({}): {}", uri.getPath(), problem);
                                        if (cached != null) return stale(cached);
                                    }
                                    return resp.mutate().body(new String(body, StandardCharsets.UTF_8)).build();
                                });
                    })
                    .onErrorResume(e -> cached != null ? Mono.just(stale(cached)) : Mono.error(e));
        };
    }

    private ClientResponse stale(Entry e) {
        staleServed.incrementAndGet();
        return toResponse(e.body(), "STALE");
    }

    private static ClientResponse toResponse(byte[] body, String state) {
        return ClientResponse.create(HttpStatus.OK)
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .header("X-Quota-Cache", state)
                .body(new String(body, StandardCharsets.UTF_8))
                .build();
    }

    /* ═════════════════════ Kota sayacı ═════════════════════ */

    private static LocalDate todayUtc() {
        return LocalDate.now(ZoneOffset.UTC);
    }

    private void rollover() {
        LocalDate now = todayUtc();
        if (!now.equals(day)) {
            day = now;
            used = 0;
            log.info("[QUOTA] Yeni gün (UTC), sayaç sıfırlandı");
        }
    }

    private int limit() {
        return headerLimit != null ? headerLimit : dailyLimit;
    }

    private synchronized boolean tryReserve() {
        rollover();
        if (used >= limit() - safetyMargin) return false;
        used++;
        return true;
    }

    private synchronized void markExhausted() {
        rollover();
        used = limit();
    }

    /** API-Football'un günlük kalan hak başlığıyla sayacı eşitler (en doğru kaynak) */
    private synchronized void syncFromHeaders(ClientResponse resp) {
        try {
            HttpHeaders h = resp.headers().asHttpHeaders();
            String rem = h.getFirst("x-ratelimit-requests-remaining");
            String lim = h.getFirst("x-ratelimit-requests-limit");
            rollover();
            if (lim != null) headerLimit = Integer.parseInt(lim.trim());
            if (rem != null) {
                int remaining = Integer.parseInt(rem.trim());
                used = Math.max(0, limit() - remaining);
            } else if (paid) {
                used++;
            }
        } catch (Exception ignored) {
            // başlık yoksa ya da bozuksa yerel sayaç geçerli
        }
    }

    /**
     * Arka plan işleri (canlı maç tarayıcısı) için izin.
     * Ücretli modda her zaman; ücretsiz modda ayarlanan aralıkta ve kullanıcılara pay kalıyorsa.
     */
    public synchronized boolean allowLivePoll() {
        if (paid) return true;
        if (livePollMinutes <= 0) return false;
        long now = System.currentTimeMillis();
        if (now - lastLivePoll < livePollMinutes * 60_000L) return false;
        rollover();
        if (limit() - used <= backgroundReserve) return false;
        lastLivePoll = now;
        return true;
    }

    /* ═════════════════════ Yanıt deposu ═════════════════════ */

    private synchronized Entry get(String key) {
        return store.get(key);
    }

    private synchronized void put(String key, byte[] body) {
        if (body.length == 0 || body.length > cacheMaxBytes / 4) return;
        Entry old = store.put(key, new Entry(body, System.currentTimeMillis(), isEmptyResult(body)));
        if (old != null) storeBytes -= old.body().length;
        storeBytes += body.length;
        Iterator<Map.Entry<String, Entry>> it = store.entrySet().iterator();
        while (storeBytes > cacheMaxBytes && it.hasNext()) {
            Map.Entry<String, Entry> eldest = it.next();
            if (eldest.getKey().equals(key)) continue;
            storeBytes -= eldest.getValue().body().length;
            it.remove();
        }
    }

    /** Hata yoksa null; varsa hata metni ("errors" alanı) */
    private static String apiError(byte[] body) {
        if (body.length == 0) return "boş yanıt";
        try {
            JsonNode root = MAPPER.readTree(body);
            JsonNode errors = root.get("errors");
            if (errors == null || errors.isNull() || errors.isEmpty()) return null;
            return errors.toString();
        } catch (Exception e) {
            return "JSON okunamadı";
        }
    }

    private static boolean isEmptyResult(byte[] body) {
        try {
            JsonNode r = MAPPER.readTree(body).get("results");
            return r != null && r.asInt(-1) == 0;
        } catch (Exception e) {
            return false;
        }
    }

    private static boolean isQuotaError(String problem) {
        String p = problem.toLowerCase();
        return p.contains("request limit") || p.contains("\"requests\"") || p.contains("reached the request");
    }

    /* ═════════════════════ Ücretsiz modda saklama süreleri ═════════════════════ */

    private static final long MIN = 60_000L;
    private static final long HOUR = 60 * MIN;
    private static final long DAY = 24 * HOUR;

    static long ttlMillis(URI uri) {
        String path = uri.getPath() == null ? "" : uri.getPath().toLowerCase();
        Map<String, String> q = UriComponentsBuilder.fromUri(uri).build().getQueryParams().toSingleValueMap();

        if (path.endsWith("/fixtures")) {
            if (q.containsKey("live")) return 10 * MIN;
            if (q.containsKey("date")) {
                try {
                    LocalDate d = LocalDate.parse(q.get("date"));
                    LocalDate today = LocalDate.now(ZoneOffset.UTC);
                    if (d.isBefore(today.minusDays(1))) return 7 * DAY;  // geçmiş günler değişmez
                    if (d.isAfter(today.plusDays(1))) return 12 * HOUR;  // ileri tarihler
                    if (!d.equals(today)) return 4 * HOUR;               // dün / yarın
                } catch (Exception ignored) { }
                return 2 * HOUR;                                         // bugün: günde ~12 istek
            }
            if (q.containsKey("id") || q.containsKey("ids")) return 30 * MIN;
            return 6 * HOUR;                                             // takım/lig fikstürleri, son-sonraki maçlar
        }
        if (path.endsWith("/fixtures/headtohead")) return DAY;
        if (path.contains("/fixtures/")) return HOUR;                    // statistics, events, lineups, players
        if (path.endsWith("/standings")) return 6 * HOUR;
        if (path.contains("/players/top")) return 12 * HOUR;
        if (path.endsWith("/predictions")) return DAY;
        if (path.endsWith("/injuries")) return 12 * HOUR;
        if (path.endsWith("/odds")) return 6 * HOUR;
        if (path.endsWith("/teams/statistics")) return 12 * HOUR;
        if (path.endsWith("/players") && q.containsKey("season")) return 12 * HOUR;
        return 7 * DAY;                                                   // takım, lig, oyuncu profili, kupa, transfer vb.
    }

    /* ═════════════════════ Durum (/api-usage) ═════════════════════ */

    public synchronized Map<String, Object> status() {
        rollover();
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("plan", paid ? "paid" : "free");
        m.put("dailyLimit", limit());
        m.put("usedToday", used);
        m.put("remaining", Math.max(0, limit() - used));
        m.put("resetsAtUtc", ZonedDateTime.of(day.plusDays(1).atStartOfDay(), ZoneOffset.UTC).toString());
        m.put("resetsIn", formatDuration(Duration.between(ZonedDateTime.now(ZoneOffset.UTC), ZonedDateTime.of(day.plusDays(1).atStartOfDay(), ZoneOffset.UTC))));
        if (!paid) {
            m.put("livePolling", livePollMinutes == 0 ? "off" : "every " + livePollMinutes + " min");
            m.put("cachedResponses", store.size());
            m.put("cacheMB", Math.round(storeBytes / 1024.0 / 1024.0 * 10) / 10.0);
            m.put("servedFromCache", hits.get());
            m.put("sentToApi", misses.get());
            m.put("servedStale", staleServed.get());
            m.put("blockedByQuota", blocked.get());
        }
        return m;
    }

    private static String formatDuration(Duration d) {
        long m = Math.max(0, d.toMinutes());
        return (m / 60) + "h " + (m % 60) + "m";
    }
}
