package com.APi.LiveScore.service.controllerService;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.APi.LiveScore.model.playerAndCoach.Coach;
import com.APi.LiveScore.model.playerAndCoach.Player;
import com.APi.LiveScore.model.playerAndCoach.PlayerStatistics;
import com.APi.LiveScore.model.playerAndCoach.PlayerTransfersApiResponse;
import com.APi.LiveScore.service.apiService.PlayerDataService;

import reactor.core.publisher.Mono;

@Component
public class PlayerService {

	@Autowired
	private PlayerDataService data;
	
	public Player getPlayerById(String id) {
		return data.getPlayerById(id).block();
	}
	
	public List<PlayerStatistics> getPlayerStatisticksById(String id, Integer season) {
		return data.getPlayerStatisticksById(id, season).block();
	}
	
	public List<PlayerTransfersApiResponse.PlayerTransfers.Transfer> getPlayerTransferssById(String id) {
		return data.getPlayerTransfers(id).block().getTransfers();
	}
	
	public Coach getCoachByTeamId(String teamId){
		return data.getCoachByTeamId(teamId).block().getFirst();
	}
	
	public List<Integer> getPlayerSeasonsById(String id) {
		return data.getPlayerSeasonsById(id).block();
	}
}
