package com.APi.LiveScore.service.controllerService;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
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
	
	@Cacheable(value = "player", key = "#id")
	public Player getPlayerById(String id) {
		return data.getPlayerById(id).block();
	}
	
	@Cacheable(value = "playerStatistic", key = "#id + '|' + #season")
	public List<PlayerStatistics> getPlayerStatisticksById(String id, Integer season) {
		return data.getPlayerStatisticksById(id, season).block();
	}
	
	@Cacheable(value = "taransfers", key = "#id")
	public List<PlayerTransfersApiResponse.PlayerTransfers.Transfer> getPlayerTransferssById(String id) {
		return data.getPlayerTransfers(id).block().getTransfers();
	}
	
	@Cacheable(value = "coach", key = "#teamId")
	public Coach getCoachByTeamId(String teamId){
		return data.getCoachByTeamId(teamId).block().getFirst();
	}
	
	@Cacheable(value = "playerSeasons", key = "#id")
	public List<Integer> getPlayerSeasonsById(String id) {
		return data.getPlayerSeasonsById(id).block();
	}
}
