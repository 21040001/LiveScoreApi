package com.APi.LiveScore.service.controllerService;
//This service file connect out api and contoller  

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;

import com.APi.LiveScore.dto.FixturesListByDate;
import com.APi.LiveScore.service.apiService.LiveScoreDataService;
import com.APi.LiveScore.model.fixturesModel.FixtureModelMain;

@Component
public class FixtureService {

	@Autowired
	private LiveScoreDataService api;

	@Cacheable(value = "matchesCache", key = "#date + '|' + #timezone")
    public List<FixturesListByDate> getFixturesByDate(String date, String timezone) {
        System.out.println("🔴🔴🔴 CACHE MISS - API'ye istek atılıyor: " + date + " | " + timezone);
        
        List<FixtureModelMain> fixtures = api.getFixtureByDate(date, timezone).block();
        List<FixturesListByDate> result = mapperFixtur(fixtures);
        
        System.out.println("✅ Veri alındı, cache'e kaydedilecek: " + result.size() + " maç");
        return result;
    }

	public List<FixturesListByDate> getFixtureByTeamFilterOfSeason(String id, String timezone, int season) {
		List<FixtureModelMain> fixtures = api.getFixtureByTeamFilterOfSeason(id, timezone, season).block();

		return mapperFixtur(fixtures);
	}

	public List<FixturesListByDate> getFixtureByTeam(String id, String timezone, int season, String from,
			String to) {
		List<FixtureModelMain> fixtures = api.getFixtureByTeam(id, timezone, season, from, to).block();

		return mapperFixtur(fixtures);
	}

	public List<FixturesListByDate> getFixtureByLeague(int id, int season, String from, String to,
			String timezone) {
		List<FixtureModelMain> fixtures = api.getFixtureByLeague(id, season, from, to, timezone).block();

		return mapperFixtur(fixtures);
	}

	public List<FixturesListByDate> getFixtureByLeagueFilterOfSeason(int id, int season, String timezone) {
		List<FixtureModelMain> fixtures = api.getFixtureByLeagueFilterOfSeason(id, season, timezone).block();

		return mapperFixtur(fixtures);
	}

	public List<FixturesListByDate> getFixtureByLeagueAndTeam(int teamId, int season, int leagueId, String timezone) {
		List<FixtureModelMain> fixtures = api.getFixtureByLeagueAndTeam(teamId, season, leagueId, timezone).block();

		return mapperFixtur(fixtures);
	}

	public List<FixturesListByDate> getFixtureByPlayer(int id, int season, String timezone) {
		List<FixtureModelMain> fixtures = api.getFixtureByPlayer(id, season, timezone).block();

		return mapperFixtur(fixtures);
	}

	

	private List<FixturesListByDate> mapperFixtur(List<FixtureModelMain> fixtures) {
		List<FixturesListByDate> listFixture = new ArrayList<>();

		for (FixtureModelMain fixture : fixtures) {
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
