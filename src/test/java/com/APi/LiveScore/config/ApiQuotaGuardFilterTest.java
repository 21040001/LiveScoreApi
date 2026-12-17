package com.APi.LiveScore.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFunction;

import reactor.core.publisher.Mono;

class ApiQuotaGuardFilterTest {

    // API'nin "her şey yolunda" yanıtı
    private static final String OK_BODY =
        "{\"errors\":[],\"results\":1,\"response\":[{\"id\":33}]}";

    // Sahte API kaç kez çağrıldı?
    private final AtomicInteger apiCalls = new AtomicInteger();

    private ApiQuotaGuard guard(boolean paid, int dailyLimit) {
        return new ApiQuotaGuard(paid, dailyLimit, 3, 40, 0, 24);
    }

    // Sahte API: her çağrıldığında sayacı artırır ve verilen yanıtı döner
    private ExchangeFunction fakeApi(HttpStatus status, String body) {
        return request -> {
            apiCalls.incrementAndGet();
            return Mono.just(ClientResponse.create(status)
                    .header("Content-Type", "application/json")
                    .body(body)
                    .build());
        };
    }

    // Görevliye bir istek gönderir ve yanıtı bekler
    private ClientResponse send(ApiQuotaGuard g, ExchangeFunction api, String url) {
        ClientRequest req = ClientRequest.create(HttpMethod.GET, URI.create(url)).build();
        return g.filter().filter(req, api).block();
    }

    private String cacheState(ClientResponse r) {
        return r.headers().asHttpHeaders().getFirst("X-Quota-Cache");
    }
    
    @Test
    void firstRequest_goesToApi() {
        ApiQuotaGuard g = guard(false, 100);

        ClientResponse r = send(g, fakeApi(HttpStatus.OK, OK_BODY), "https://x/teams?id=33");

        assertThat(apiCalls.get()).isEqualTo(1);
        assertThat(r.bodyToMono(String.class).block()).isEqualTo(OK_BODY);
    }
    
    @Test
    void secondRequest_sameUrl_servedFromCache() {
        ApiQuotaGuard g = guard(false, 100);
        ExchangeFunction api = fakeApi(HttpStatus.OK, OK_BODY);

        send(g, api, "https://x/teams?id=33");
        ClientResponse r = send(g, api, "https://x/teams?id=33");

        assertThat(apiCalls.get()).isEqualTo(1);          // API'ye sadece 1 kez gitti
        assertThat(cacheState(r)).isEqualTo("HIT");
        assertThat(g.status())                             // status() burada ölçüm aracı
            .containsEntry("sentToApi", 1L)
            .containsEntry("servedFromCache", 1L);
    }
    
    @Test
    void quotaExhausted_noCache_returnsBlocked() {
        ApiQuotaGuard g = guard(false, 5);   // 5 - safetyMargin(3) = 2 istek hakkı
        ExchangeFunction api = fakeApi(HttpStatus.OK, OK_BODY);

        send(g, api, "https://x/teams?id=1");
        send(g, api, "https://x/teams?id=2");
        ClientResponse r = send(g, api, "https://x/teams?id=3");   // 3. istek

        assertThat(apiCalls.get()).isEqualTo(2);          // 3. istek API'ye gitmedi
        assertThat(cacheState(r)).isEqualTo("BLOCKED");
    }
    
    @Test
    void apiReportsQuotaError_blocksNextRequests() {
        ApiQuotaGuard g = guard(false, 100);
        String limitBody = "{\"errors\":{\"requests\":\"You have reached the request limit for the day\"},\"results\":0}";

        send(g, fakeApi(HttpStatus.OK, limitBody), "https://x/teams?id=1");
        ClientResponse r = send(g, fakeApi(HttpStatus.OK, OK_BODY), "https://x/teams?id=2");

        assertThat(cacheState(r)).isEqualTo("BLOCKED");
        assertThat(g.status()).containsEntry("remaining", 0);
    }
    
    @Test
    void paidPlan_alwaysCallsApi() {
        ApiQuotaGuard g = guard(true, 100);
        ExchangeFunction api = fakeApi(HttpStatus.OK, OK_BODY);

        send(g, api, "https://x/teams?id=33");
        send(g, api, "https://x/teams?id=33");

        assertThat(apiCalls.get()).isEqualTo(2);
    }
    
}