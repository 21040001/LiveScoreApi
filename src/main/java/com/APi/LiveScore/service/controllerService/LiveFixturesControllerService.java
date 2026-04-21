package com.APi.LiveScore.service.controllerService;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
public class LiveFixturesControllerService {
	private final SimpMessagingTemplate messagingTemplate;

	public LiveFixturesControllerService(SimpMessagingTemplate messagingTemplate) {
		super();
		this.messagingTemplate = messagingTemplate;
	}
	
}
