package com.APi.LiveScore.controller;


import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.APi.LiveScore.model.TeamDto;
import com.APi.LiveScore.model.teamsModel.TeamSquad;
import com.APi.LiveScore.model.teamsModel.TeamStatistics;
import com.APi.LiveScore.model.teamsModel.Teams;
import com.APi.LiveScore.service.controllerService.TeamsService;

@RestController
@RequestMapping("/teams")
public class TeamController {

	@Autowired
	private TeamsService service;
	
	@GetMapping("")
	public TeamDto getTeamById(@RequestParam String team){
		return service.getTeamInfo(team);
	}
	
	@GetMapping("/squad")
	public List<TeamSquad> getTeamSquadById(@RequestParam String id){
		return service.getTeamSquad(id);
	}
	
	@GetMapping("/statistics")
	public TeamStatistics getTeamStatisticsByIdAndSeasonAndLeague(@RequestParam String teamId,@RequestParam String league,@RequestParam int season){
		return service.getTeamStatisticsByIdAndSeasonAndLeague(teamId, league, season);
	}
}
