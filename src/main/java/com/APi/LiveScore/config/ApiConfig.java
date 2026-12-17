package com.APi.LiveScore.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import io.netty.channel.ChannelOption;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;

import com.github.benmanes.caffeine.cache.Caffeine;

import reactor.core.publisher.Mono;
import reactor.netty.http.client.HttpClient;
import java.time.Duration;
import java.util.Arrays;
import java.util.concurrent.TimeUnit;

@Configuration
@EnableCaching
public class ApiConfig {

    private static final Logger log = LoggerFactory.getLogger(ApiConfig.class);

    @Value("${rapidapi.base-url}")
    private String baseUrl;

    @Value("${rapidapi.key}")
    private String apiKey;

    @Value("${rapidapi.host}")
    private String apiHost;

    @Value("${app.api.timeout}")
    private int timeout;
    
    @Bean(name = "cacheManager")
    @Primary
    public CacheManager cacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager();
        cacheManager.setCacheNames(Arrays.asList("teamActiveLeague","teamLeague","nextFiveFixturesByLeagueRange","leagueById","playerSeasons","coach","taransfers","playerStatistic","player","leagueStandings","leagueTopScorer","nextThreeFixturesByDate","lastFiveFixturesById","teamInfoCacheById","teamSattisticsCacheById","teamDtoInfoCacheById","teamSquadCacheById","fixtureH2H","lastFixtureResults","fixturePlayerStatistics","fixtureStatistics","fixtureLineups","fixtureEvents","fixturesByPlayerSeason","fixturesByLeagueAndTeam","fixturesByLeagueSeason","fixturesByLeagueRange","fixturesByTeamSeason","playerTrophies","playerSidelined","playerTeams","playerRecent","teamPlayerStats","teamMissing","leagueTopPlayers","fixturePrediction"));
        cacheManager.setCaffeine(caffeineCacheBuilder(30,50));
        cacheManager.setAsyncCacheMode(false);
        return cacheManager;
    }
    
    @Bean(name = "fixtureCacheManager")
    public CacheManager fixtureCacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager();
        cacheManager.setCacheNames(Arrays.asList("fixtureById","fixturesByDate"));
        cacheManager.setCaffeine(caffeineCacheBuilder(60,40));
        cacheManager.setAsyncCacheMode(false);
        return cacheManager;
    }
    
    @Bean(name = "playerRepoService")
    public CacheManager playerRepoService() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager();
        cacheManager.setCacheNames(Arrays.asList("findAllByIdIn","findByPosition","findByTeam_TeamId"));
        cacheManager.setCaffeine(caffeineCacheBuilder(60,200));
        cacheManager.setAsyncCacheMode(false);
        return cacheManager;
    }
    
    @Bean(name = "specialCup")
    public CacheManager specialCupCacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager();
        cacheManager.setCacheNames(Arrays.asList("standingSpecialCup","finishedFixtures"));
        cacheManager.setCaffeine(caffeineCacheBuilder(60,200));
        cacheManager.setAsyncCacheMode(false);
        return cacheManager;
    }

    @Bean(name = "repoCacheManager")
    public CacheManager repoCacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager();
        cacheManager.setCacheNames(Arrays.asList("tokensByFavoritePlayer","tokensByFavoriteTeam","tokensByFavoriteLeague"));
        cacheManager.setCaffeine(caffeineCacheBuilder(60, 1000));
        cacheManager.setAsyncCacheMode(false);
        return cacheManager;
    }
    
    Caffeine<Object, Object> caffeineCacheBuilder(int time, int maxsize ) {
        return Caffeine.newBuilder()
                .initialCapacity(16)
                .maximumSize(maxsize)
                .expireAfterWrite(time, TimeUnit.MINUTES)
                .recordStats();
    }
    
    
    
    @Bean
    public WebClient footballApiWebClient(ApiQuotaGuard quotaGuard) { //Api-Footbala giden butun istek webclient uzerinden geciyor 
    	

        HttpClient httpClient = HttpClient.create()
                .responseTimeout(Duration.ofMillis(timeout))
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, timeout);

        return WebClient.builder()
                .baseUrl(baseUrl)
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader("x-rapidapi-key", apiKey)
                .defaultHeader("x-rapidapi-host", apiHost)
                .defaultHeader(HttpHeaders.USER_AGENT, "LiveScoreApp/1.0")
                .exchangeStrategies(ExchangeStrategies.builder()
                        .codecs(config -> config.defaultCodecs()
                                .maxInMemorySize(16 * 1024 * 1024)) // ✅ EKLEDİK
                        .build())
                .filter(quotaGuard.filter())   // API_PAID=false iken günlük 100 istek koruması
                .filter(logRequest())
                .filter(logResponse())
                .build();
    }


    private static ExchangeFilterFunction logRequest() {
        return ExchangeFilterFunction.ofRequestProcessor(clientRequest -> {
            log.debug("[HTTP] --> {} {}", clientRequest.method(), clientRequest.url());
            return Mono.just(clientRequest);
        });
    }

    private static ExchangeFilterFunction logResponse() {
        return ExchangeFilterFunction.ofResponseProcessor(clientResponse -> {
            log.debug("[HTTP] <-- {}", clientResponse.statusCode());
            return Mono.just(clientResponse);
        });
    }
}
