package com.APi.LiveScore.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.APi.LiveScore.dto.EventsDto;
import com.APi.LiveScore.dto.FixtureH2HDto;
import com.APi.LiveScore.dto.FixtureStatsDto;
import com.APi.LiveScore.dto.FixturesListByDate;
import com.APi.LiveScore.dto.PlayerStatisticDto;
import com.APi.LiveScore.dto.SectionFixtureListDto;
import com.APi.LiveScore.model.fixturesModel.FixtureModel;
import com.APi.LiveScore.model.fixturesModel.Lineups;
import com.APi.LiveScore.service.controllerService.FixtureService;
import com.APi.LiveScore.utils.SectionGroupedUtil;

@RestController
@RequestMapping("/fixtures")
public class FixtureController {

	@Autowired
	private FixtureService service;
	@Autowired
	private SectionGroupedUtil sectionService;

	@RequestMapping(value = "/dashbord", method = { RequestMethod.POST, RequestMethod.HEAD })
	public void dashbord() {
		System.out.print("live dashbord chaqirdi");
	}

	@GetMapping("")
	public List<FixturesListByDate> getFixtureByDate(@RequestParam String date, @RequestParam String timezone) {
		return service.getFixturesByDate(date, timezone);
	}
	
	@GetMapping("/byLeagueAndDate")
	public List<FixturesListByDate> getFixtureByDateAndByLeague(@RequestParam String date, @RequestParam String timezone, @RequestParam String league) {
		System.out.println("burdasin");
		return sectionService.getGroupedMatchesByLeague(date, timezone, league);
	}

	@GetMapping("/full")
	public List<SectionFixtureListDto> getFixtureSectionListByDate(@RequestParam String date,
			@RequestParam String timezone, @RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size // Her seferinde 10 lig gönder
	){
		return sectionService.getGroupedMatches(date, timezone, page, size);
	}

	@GetMapping("/fullStatus") // bu istek ile matcheslerin durumlerini de filterleyip aliyoruz live finished
								// upcoming gibi
	public List<SectionFixtureListDto> getFixturesListByStatus(@RequestParam String status, @RequestParam String date,
			@RequestParam String timezone, @RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size // Her seferinde 10 lig gönder
	) {
		return sectionService.getGroupedMatchesByStatus(status, date, timezone, page, size);
	}

	@GetMapping("/league")
	public List<FixturesListByDate> getFixtureByDate(@RequestParam int leagueId, @RequestParam int season) {
		return service.getFixtureByLeague(leagueId, season);
	}

	@GetMapping("/league/next")
	public List<FixturesListByDate> getNextFiveFixtureByLeague(@RequestParam int leagueId, @RequestParam int season) {
		return service.getNextFiveFixtureByLeague(leagueId, season);
	}

	@GetMapping("/last")
	public List<FixturesListByDate> getLastFiveFixtureById(@RequestParam String id) {
		return service.getLastFiveFixturesById(id, "Europe/Istanbul");
	}

	@GetMapping("/next")
	public List<FixturesListByDate> getNextThreeFixtureById(@RequestParam String id) {
		return service.getNextThreeFixturesById(id, "Europe/Istanbul");
	}

	@GetMapping("/")
	public FixtureModel getFixture(@RequestParam String id, @RequestParam String timezone) {
		return service.getFixtureById(id, timezone);
	}

	@GetMapping("/team")
	public List<FixturesListByDate> getFixtureByTeamFilterOfSeason(@RequestParam String id,
			 @RequestParam int season) {
		return service.getFixtureByTeamFilterOfSeason(id, "Europe/Istanbul", season);
	}

	@GetMapping(value = "/events")
	public List<EventsDto> fixture(@RequestParam String fixtureId) {
		return service.getEventsByFixtureId(fixtureId);
	}

	@GetMapping(value = "/lineups")
	public List<Lineups> getLineupByFixtureId(@RequestParam String fixtureId) {
		return service.getLineupsByFixture(fixtureId);
	}

	@GetMapping(value = "/statistic")
	public List<FixtureStatsDto> getStatisticByFixtureId(@RequestParam String fixtureId) {
		return service.getFixtureStatisticsByFixtureId(fixtureId);
	}

	@GetMapping(value = "/players")
	public List<PlayerStatisticDto> getPlayerStatisticsByFixtureId(@RequestParam String fixtureId) {
		return service.getFixturePlayerStatisticsByFixtureId(fixtureId);
	}

	@GetMapping(value = "/h2h")
	public List<FixtureH2HDto> getH2HByTeamsId(@RequestParam String awayTeamId, @RequestParam String homeTeamId) {
		return service.getH2HByTeamsId(awayTeamId, homeTeamId);
	}

	@GetMapping(value = "/lastes")
	public List<FixtureModel> getLastFixturesResults(@RequestParam String teamId, @RequestParam int season,
			@RequestParam String leagueId, @RequestParam int countLastes) {
		return service.getLastFixturesResults(teamId, season, leagueId, countLastes);
	}


	@Autowired
	private com.APi.LiveScore.service.controllerService.FixtureExtraService extra;

	/** Maç tahmini: kazanma olasılıkları, form ve karşılaştırma (API-Football /predictions) */
	@GetMapping(value = "/prediction")
	public Map<String, Object> getFixturePrediction(@RequestParam String fixtureId) {
		return extra.getPrediction(fixtureId);
	}

	/** Oyuncuların maçtaki puan, dakika, gol, asist, kart bilgileri (takım ve forma numarasıyla) */
	@GetMapping(value = "/playerStats")
	public List<Map<String, Object>> getFixturePlayerStats(@RequestParam String fixtureId,
			@RequestParam(defaultValue = "false") boolean finished) {
		return extra.getPlayerStats(fixtureId, finished);
	}
}
