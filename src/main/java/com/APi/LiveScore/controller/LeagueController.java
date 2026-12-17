package com.APi.LiveScore.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.APi.LiveScore.model.league.StandingModel;
import com.APi.LiveScore.model.league.League;
import com.APi.LiveScore.model.league.Leagues;
import com.APi.LiveScore.model.playerAndCoach.PlayerStatistics;
import com.APi.LiveScore.service.controllerService.LeagueExtraService;
import com.APi.LiveScore.service.controllerService.LeagueService;

@RestController
@RequestMapping("/league")
public class LeagueController {

	@Autowired
	private LeagueService service;

	@Autowired
	private LeagueExtraService extra;
	
	@GetMapping("")
	public Leagues getLeagueById(@RequestParam String id) {
		return service.getLeagueById(id);
	}
	
	@GetMapping("/scorers")
	public List<PlayerStatistics> getTopScorerByLeague(@RequestParam String league, @RequestParam String season) {
		return service.getTopScorerByLeague(league, season);
	}
	
	@GetMapping("/standing")
	public StandingModel getStandingByLeague(@RequestParam String league, @RequestParam String season) {
		return service.getStandingByLeague(league, season);
	}
	
	@GetMapping("/team")
	public List<League> getLeagueByTeam(@RequestParam int teamId) {
		return service.getLeagueByTeam(teamId);
	}
	
	@GetMapping("/active/team")
	public List<League> getActiveLeagueByTeam(@RequestParam int teamId) {
		return service.getActiveLeaguesByTeamAndSeason(teamId);
	}

	/** Oyuncu sıralaması: type = goals | assists | yellow | red (en fazla 20 oyuncu) */
	@GetMapping("/topPlayers")
	public List<Map<String, Object>> getLeagueTopPlayers(@RequestParam String league, @RequestParam String season,
			@RequestParam(defaultValue = "goals") String type) {
		return extra.getTopPlayers(league, season, type);
	}
}
