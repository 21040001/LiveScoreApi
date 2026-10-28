package com.APi.LiveScore.controller;


import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.APi.LiveScore.model.TeamDto;
import com.APi.LiveScore.model.teamsModel.TeamSquad;
import com.APi.LiveScore.model.teamsModel.TeamStatistics;
import com.APi.LiveScore.service.controllerService.TeamExtraService;
import com.APi.LiveScore.service.controllerService.TeamsService;

@RestController
@RequestMapping("/teams")
public class TeamController {

	@Autowired
	private TeamsService service;

	@Autowired
	private TeamExtraService extra;
	
	@GetMapping("")
	public TeamDto getTeamById(@RequestParam String team){
		return service.getTeamInfo(team);
	}
	
	@GetMapping("/squad")
	public List<TeamSquad> getTeamSquadById(@RequestParam String id){
		return service.getTeamSquad(id);
	}
	
	@GetMapping("/statistics")
	public List<TeamStatistics> getTeamStatisticsByIdAndSeasonAndLeague(@RequestParam String teamId,@RequestParam int season){
		return service.getTeamStatisticsByIdAndSeasonAndLeague(teamId, season);
	}

	/** Kadrodaki oyuncuların bu sezonki maç/dakika/gol/asist/puanları (dakikaya göre sıralı) */
	@GetMapping("/players")
	public List<Map<String, Object>> getTeamPlayerStats(@RequestParam String teamId, @RequestParam int season) {
		return extra.getPlayerStats(teamId, season);
	}

	/** Sıradaki maçta sakatlık/ceza nedeniyle olmayacak oyuncular */
	@GetMapping("/missing")
	public Map<String, Object> getTeamMissingPlayers(@RequestParam String teamId) {
		return extra.getMissingPlayers(teamId);
	}
}
