package com.APi.LiveScore.service.controllerService;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;

import com.APi.LiveScore.model.league.StandingModel;
import com.APi.LiveScore.model.league.League;
import com.APi.LiveScore.model.league.Leagues;
import com.APi.LiveScore.model.playerAndCoach.PlayerStatistics;
import com.APi.LiveScore.service.apiService.LeaguesDataService;
import com.APi.LiveScore.utils.SectionGroupedUtil;

@Component
public class LeagueService {
	
	@Autowired
	private LeaguesDataService data ; 
	
	@Cacheable(value = "leagueById", key = "#id")
	@Cacheable(value = "leagueById", key = "#id") // eskiden her açılışta API'ye gidiyordu
	public Leagues getLeagueById(String id) {
		return data.getLeague(id).block();
	}

	@Cacheable(value = "leagueTopScorer", key = "#league + '|' + #season")
	public List<PlayerStatistics> getTopScorerByLeague(String league, String season) {
		return data.getTopScorerByLeague(league, season).block();
	}
	
	@Cacheable(value = "leagueStandings", key = "#league + '|' + #season")
	public StandingModel getStandingByLeague(String league, String season) {
		return data.getStandingByLeague(league, season).block().getFirst();
	}
	
	@Cacheable(value = "teamLeague", key = "#teamId")
	public List<League> getLeagueByTeam(int teamId) {
		return SectionGroupedUtil.getLeaguesByTeam(data.getLeaguesByTeam(teamId).block());
	}
	
	@Cacheable(value = "teamActiveLeague", key = "#teamId")
	public List<League> getActiveLeaguesByTeamAndSeason(int teamId) {
		return SectionGroupedUtil.getActiveLeaguesByTeamAndSeason(data.getLeaguesByTeam(teamId).block());
	}
	
	public List<Leagues> getAllLeague() {
		return data.getAllLeagues().block();
	}
}
