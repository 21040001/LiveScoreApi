package com.APi.LiveScore.service.controllerService;
//This service file connect out api and contoller  

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.APi.LiveScore.dto.FixturesListByDate;
import com.APi.LiveScore.service.apiService.LiveScoreDataService;
import com.APi.LiveScore.model.fixturesModel.FixtureModelMain;

@Component
public class FixtureService {
	
	@Autowired
	private LiveScoreDataService api ;

			
	public List<FixturesListByDate> getFixturesByDate(String date, String timezone){
	    List<FixtureModelMain> fixtures = api.getFixtureByDate(date, timezone).block();
	    List<FixturesListByDate> listFixture = new ArrayList<>();

	    for(FixtureModelMain fixture : fixtures) {
	        FixturesListByDate e = new FixturesListByDate();
	        e.setId(fixture.getFixture().getId());
	        e.setLeague(fixture.getLeague().getName());
	        e.setAwayClub(fixture.getTeams().getAway().getName());
	        e.setAwayScore(fixture.getGoals().getAway());
	        e.setElapsed(fixture.getFixture().getStatus().getElapsed());
	        e.setHomeClub(fixture.getTeams().getHome().getName());
	        e.setHomeScore(fixture.getGoals().getHome());
	        e.setStatu(fixture.getFixture().getStatus().getLongStatus());
	        e.setHomeLogo(fixture.getTeams().getHome().getLogo());
	        e.setHomeTeamId(fixture.getTeams().getHome().getId());
	        e.setAwayLogo(fixture.getTeams().getAway().getLogo());
	        e.setAwayTeamId(fixture.getTeams().getAway().getId());
	        e.setRound(fixture.getLeague().getRound());
	        listFixture.add(e);
	    }

	    return listFixture;
	}

	
	
}


