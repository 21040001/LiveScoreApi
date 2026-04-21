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
	
	@Scheduled(fixedRate = 5000)
	private void getAllLiveFixtures() {
		LocalDate today = LocalDate.now();
		List<FixtureModel> fixtures = api.getFixtureByDate(String.valueOf(today), "Europe/Istanbul").block();
		System.out.println(fixtures.size());
		//processor.processEvents(fixtures);
	}
	
}
