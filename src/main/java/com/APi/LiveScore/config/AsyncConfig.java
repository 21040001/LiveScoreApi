package com.APi.LiveScore.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import java.util.concurrent.Executor;

@Configuration
public class AsyncConfig {

    @Bean(name = "taskExecutor")
    public Executor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);   // Başlangıçta aktif thread sayısı
        executor.setMaxPoolSize(10);  // Maksimum çıkabileceği thread sayısı
        executor.setQueueCapacity(100); // Kuyruk kapasitesi
        executor.setThreadNamePrefix("AsenkronThread-");
        executor.initialize();
        return executor;
    }
    
    @Bean(name = "fixturesCached")
    public Executor fixturesCached() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);   // Başlangıçta aktif thread sayısı
        executor.setMaxPoolSize(10);  // Maksimum çıkabileceği thread sayısı
        executor.setQueueCapacity(100); // Kuyruk kapasitesi
        executor.setThreadNamePrefix("AsenkronThread-");
        executor.initialize();
        return executor;
    }
    
    @Bean(name = "multicastNotification")
    public Executor MulticastNotification() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);   // Başlangıçta aktif thread sayısı
        executor.setMaxPoolSize(5);  // Maksimum çıkabileceği thread sayısı
        executor.setQueueCapacity(100); // Kuyruk kapasitesi
        executor.setThreadNamePrefix("AsenkronThread-");
        executor.initialize();
        return executor;
    }
    
    @Bean(name = "startedOfMatches")
    public Executor finishedFixtureCached() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);   // Başlangıçta aktif thread sayısı
        executor.setMaxPoolSize(10);  // Maksimum çıkabileceği thread sayısı
        executor.setQueueCapacity(100); // Kuyruk kapasitesi
        executor.setThreadNamePrefix("AsenkronThread-");
        executor.initialize();
        return executor;
    }
    
    @Bean(name = "finishedFixtureCached")
    public Executor sendNotificationStartedOfMatches() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);   // Başlangıçta aktif thread sayısı
        executor.setMaxPoolSize(10);  // Maksimum çıkabileceği thread sayısı
        executor.setQueueCapacity(100); // Kuyruk kapasitesi
        executor.setThreadNamePrefix("AsenkronThread-");
        executor.initialize();
        return executor;
    }
    
    @Bean(name = "handleMatchStart")
    public Executor handleMatchStart() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);   // Başlangıçta aktif thread sayısı
        executor.setMaxPoolSize(10);  // Maksimum çıkabileceği thread sayısı
        executor.setQueueCapacity(100); // Kuyruk kapasitesi
        executor.setThreadNamePrefix("AsenkronThread-");
        executor.initialize();
        return executor;
    }
    
    @Bean(name = "upcomingMatchNotification")
    public Executor upcomingMatchNotification() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);   // Başlangıçta aktif thread sayısı
        executor.setMaxPoolSize(10);  // Maksimum çıkabileceği thread sayısı
        executor.setQueueCapacity(100); // Kuyruk kapasitesi
        executor.setThreadNamePrefix("AsenkronThread-");
        executor.initialize();
        return executor;
    }
    
    @Bean(name = "finishedOfMatches")
    public Executor sendNotificationFinishedOfMatches() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);   // Başlangıçta aktif thread sayısı
        executor.setMaxPoolSize(10);  // Maksimum çıkabileceği thread sayısı
        executor.setQueueCapacity(100); // Kuyruk kapasitesi
        executor.setThreadNamePrefix("AsenkronThread-");
        executor.initialize();
        return executor;
    }
    
    @Bean(name = "handleNewEvent")
    public Executor handleNewEvent() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);   // Başlangıçta aktif thread sayısı
        executor.setMaxPoolSize(10);  // Maksimum çıkabileceği thread sayısı
        executor.setQueueCapacity(100); // Kuyruk kapasitesi
        executor.setThreadNamePrefix("AsenkronThread-");
        executor.initialize();
        return executor;
    }
    
    
}