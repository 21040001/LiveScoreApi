package com.APi.LiveScore.service.controllerService;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.APi.LiveScore.model.league.StandingModel;
import com.APi.LiveScore.model.league.Leagues;
import com.APi.LiveScore.model.playerAndCoach.PlayerStatistics;
import com.APi.LiveScore.service.apiService.LeaguesDataService;

@Component
public class LeagueService {
	
	@Autowired
	private LeaguesDataService data ; 
	
	public Leagues getLeagueById(String id) {
		return data.getLeague(id).block();
	}

	public List<PlayerStatistics> getTopScorerByLeague(String league, String season) {
		return data.getTopScorerByLeague(league, season).block();
	}
	
	
	public StandingModel getStandingByLeague(String league, String season) {
		return data.getStandingByLeague(league, season).block().getFirst();
	}
}
