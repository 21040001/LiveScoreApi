package com.APi.LiveScore.specialCup.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.APi.LiveScore.dto.FixturesListByDate;
import com.APi.LiveScore.specialCup.model.LeagueStandingsResponse;
import com.APi.LiveScore.specialCup.service.SpecialCupService;

@RestController
@RequestMapping("/special/cup")
public class SpecialCupController {

	@Autowired
	private SpecialCupService service;
	
	@GetMapping("/standing")
	public LeagueStandingsResponse specialCupStanding(@RequestParam String id, @RequestParam String season) {
		return service.getStandingSpecialCup(id, season);
	}
	
	@GetMapping("/fixtures")
	public List<FixturesListByDate> getFixturesByStatuAndLeague(@RequestParam String id, @RequestParam String season, String statu) {
		return service.getFinishedFixtures(id, season, statu);
	}
	
}
