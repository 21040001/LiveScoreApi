package com.APi.LiveScore.notification.service;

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
	
	@Scheduled(fixedRate = 3000)
	private void getAllLiveFixtures() {
		List<FixtureModel> fixtures = api.getAllLiveFixtures().block();
		processor.processEvents(fixtures);
	}
	
}
