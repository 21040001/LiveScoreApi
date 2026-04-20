package com.APi.LiveScore;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.ApplicationContext;
import org.springframework.scheduling.annotation.EnableScheduling;


@SpringBootApplication
@EnableCaching
@EnableScheduling
public class LiveScoreApplication {

	public static void main(String[] args) {
		// ✅ Spring Context'i başlat
		ApplicationContext context = SpringApplication.run(LiveScoreApplication.class, args);

	}
}
