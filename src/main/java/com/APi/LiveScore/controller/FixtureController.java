package com.APi.LiveScore.controller;


import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.APi.LiveScore.dto.EventsDto;
import com.APi.LiveScore.dto.FixturesListByDate;
import com.APi.LiveScore.dto.MatchDetail;
import com.APi.LiveScore.model.fixturesModel.FixtureModel;
import com.APi.LiveScore.model.fixturesModel.H2H;
import com.APi.LiveScore.model.fixturesModel.Lineups;
import com.APi.LiveScore.model.fixturesModel.PlayersStatistics;
import com.APi.LiveScore.model.fixturesModel.TeamStatistics;
import com.APi.LiveScore.service.controllerService.FixtureService;

@RestController
@RequestMapping("/fixtures")
public class FixtureController {

	@Autowired
	private FixtureService service;
	
	@RequestMapping(value = "/dashbord", method = {RequestMethod.POST, RequestMethod.HEAD})
	public void dashbord() {
	    System.out.print("live dashbord chaqirdi");
	}
	
	@GetMapping("")
	public List<FixturesListByDate> getFixtureByDate(@RequestParam String date, @RequestParam String timezone){
		return service.getFixturesByDate(date, timezone);
	}
	
	@GetMapping("/detail")
	public MatchDetail getFixtureDetail(@RequestParam String id, @RequestParam String timezone){
		return service.getFixtureDetailById(id, timezone);
	}
	
	
	@GetMapping(value = "/events")
	public List<EventsDto> fixture(String fixtureId) {
	    return service.getEventsByFixtureId(fixtureId);
	}
	
	@GetMapping(value = "/lineups")
	public List<Lineups> getLineupByFixtureId(String fixtureId) {
	    return service.getLineupsByFixture(fixtureId);
	}
	
	@GetMapping(value = "/statistic")
	public List<TeamStatistics> getStatisticByFixtureId(String fixtureId) {
	    return service.getFixtureStatisticsByFixtureId(fixtureId);
	}
	
	@GetMapping(value = "/players")
	public List<PlayersStatistics> getPlayerStatisticsByFixtureId(String fixtureId) {
	    return service.getFixturePlayerStatisticsByFixtureId(fixtureId);
	}
	
	@GetMapping(value = "/h2h")
	public List<H2H> getH2HByTeamsId(String awayTeamId, String homeTeamId) {
	    return service.getH2HByTeamsId(awayTeamId, homeTeamId);
	}
	
	@GetMapping(value = "/lastes")
	public List<FixtureModel> getLastFixturesResults(@RequestParam String teamId,@RequestParam int season,@RequestParam String leagueId,@RequestParam int countLastes) {
	    return service.getLastFixturesResults(teamId, season, leagueId, countLastes);
	}
	
}
