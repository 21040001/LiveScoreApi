package com.APi.LiveScore.specialCup.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import com.APi.LiveScore.dto.FixturesListByDate;
import com.APi.LiveScore.mapper.FixtureMappers;
import com.APi.LiveScore.model.fixturesModel.FixtureModel;
import com.APi.LiveScore.specialCup.apiService.SpecialCupApiService;
import com.APi.LiveScore.specialCup.model.LeagueStandingsResponse;

@Service
public class SpecialCupService {

	@Autowired
	private SpecialCupApiService service;
	@Autowired 
	private FixtureMappers mapper;
	
	@Cacheable(value = "standingSpecialCup", key = "#id + '|' + #season", cacheManager = "specialCup")
	public LeagueStandingsResponse getStandingSpecialCup(String id, String season) {
		return service.getStandingSpecialCup(id, season).block();
	}
	
	@Cacheable(value = "finishedFixtures", key = "#league + '|' + #season + '|' + #statu", cacheManager = "specialCup")
	public List<FixturesListByDate> getFinishedFixtures(String league, String season, String statu){
		List<FixtureModel> fixtures = service.getFinishedFixtureByLeague(league, season, statu).block();
		return mapper.mapperFixtur(fixtures);
	}
	
	
}
