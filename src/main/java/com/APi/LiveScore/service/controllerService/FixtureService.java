package com.APi.LiveScore.service.controllerService;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;

import com.APi.LiveScore.dto.EventsDto;
import com.APi.LiveScore.dto.FixtureH2HDto;
import com.APi.LiveScore.dto.FixtureStatsDto;
import com.APi.LiveScore.dto.FixturesListByDate;
import com.APi.LiveScore.dto.PlayerStatisticDto;
import com.APi.LiveScore.mapper.FixtureMappers;
import com.APi.LiveScore.model.fixturesModel.Events;
import com.APi.LiveScore.model.fixturesModel.FixtureModel;
import com.APi.LiveScore.model.fixturesModel.H2H;
import com.APi.LiveScore.model.fixturesModel.Lineups;
import com.APi.LiveScore.model.fixturesModel.PlayerSPlayers;
import com.APi.LiveScore.model.fixturesModel.PlayersStatistics;
import com.APi.LiveScore.model.fixturesModel.StartXI;
import com.APi.LiveScore.model.fixturesModel.Substitute;
import com.APi.LiveScore.model.fixturesModel.TeamStatistics;
import com.APi.LiveScore.model.playerAndCoach.Player;
import com.APi.LiveScore.persistence.entity.PlayerList;
import com.APi.LiveScore.persistence.repository.PlayerRepository;
import com.APi.LiveScore.persistence.service.PlayerControllerService;
import com.APi.LiveScore.service.apiService.FixtureDataService;

@Component
public class FixtureService {

	@Autowired
	private FixtureDataService api;
	@Autowired 
	private FixtureMappers mapper;
	@Autowired
	private PlayerRepository playerRepository;
	@Autowired
	private PlayerService service;

	/* ========================= FIXTURE LIST ========================= */

	@Cacheable(value = "fixturesByDate", key = "#date + '|' + #timezone", cacheManager = "fixtureCacheManager")
	public List<FixturesListByDate> getFixturesByDate(String date, String timezone) {
		List<FixtureModel> fixtures = api.getFixtureByDate(date, timezone).block();
		return mapper.mapperFixtur(fixtures);
	}
	
	@Cacheable(value = "lastFiveFixturesById", key = "#id + '|' + #timezone")
	public List<FixturesListByDate> getLastFiveFixturesById(String id, String timezone) {
		List<FixtureModel> fixtures = api.getLastFiveFixturesByTeamId(id, timezone);
		return mapper.mapperFixtur(fixtures);
	}
	
	@Cacheable(value = "nextThreeFixturesByDate", key = "#id + '|' + #timezone")
	public List<FixturesListByDate> getNextThreeFixturesById(String id, String timezone) {
		List<FixtureModel> fixtures = api.getNextThreeFixturesByTeamId(id, timezone);
		return mapper.mapperFixtur(fixtures);
	}

	@Cacheable(value = "fixturesByTeamSeason", key = "#id + '|' + #season + '|' + #timezone")
	public List<FixturesListByDate> getFixtureByTeamFilterOfSeason(
			String id, String timezone, int season) {

		List<FixtureModel> fixtures =
				api.getFixtureByTeamFilterOfSeason(id, timezone, season).block();
		return mapper.mapperFixtur(fixtures);
	}
	@Cacheable(value = "lastFixtureResults", key = "#id + '|' + #timezone + '|' + #season") public List<FixtureModel> getLastFixturesResults(String teamId, int season, String leagueId, int countLastes) { 
		return api.getLastFixturesByTeamId(teamId, season, leagueId, countLastes); 
		}

	@Cacheable(value = "fixtureById", key = "#id + '|' + #timezone", cacheManager = "fixtureCacheManager")
	public FixtureModel getFixtureById(String id, String timezone) {
		return api.getFixtureById(id, timezone).block();
	}

	@Cacheable(
		value = "fixturesByLeagueRange",
		key = "#id + '|' + #season + '|' + #from + '|' + #to + '|' + #timezone"
	)
	public List<FixturesListByDate> getFixtureByLeague(
			int id, int season) {

		List<FixtureModel> fixtures =
				api.getFixtureByLeague(id, season).block();
		return mapper.mapperFixtur(fixtures);
	}
	
	@Cacheable(
			value = "nextFiveFixturesByLeagueRange",
			key = "#id + '|' + #season + '|' + #from + '|' + #to + '|' + #timezone"
		)
		public List<FixturesListByDate> getNextFiveFixtureByLeague(
				int id, int season) {

			List<FixtureModel> fixtures =
					api.getNextFiveFixtureByLeague(id, season).block();
			return mapper.mapperFixtur(fixtures);
		}

	@Cacheable(value = "fixturesByLeagueSeason", key = "#id + '|' + #season + '|' + #timezone")
	public List<FixturesListByDate> getFixtureByLeagueFilterOfSeason(
			int id, int season, String timezone) {

		List<FixtureModel> fixtures =
				api.getFixtureByLeagueFilterOfSeason(id, season, timezone).block();
		return mapper.mapperFixtur(fixtures);
	}

	@Cacheable(
		value = "fixturesByLeagueAndTeam",
		key = "#teamId + '|' + #leagueId + '|' + #season + '|' + #timezone"
	)
	public List<FixturesListByDate> getFixtureByLeagueAndTeam(
			int teamId, int season, int leagueId, String timezone) {

		List<FixtureModel> fixtures =
				api.getFixtureByLeagueAndTeam(teamId, season, leagueId, timezone).block();
		return mapper.mapperFixtur(fixtures);
	}

	@Cacheable(value = "fixturesByPlayerSeason", key = "#id + '|' + #season + '|' + #timezone")
	public List<FixturesListByDate> getFixtureByPlayer(
			int id, int season, String timezone) {

		List<FixtureModel> fixtures =
				api.getFixtureByPlayer(id, season, timezone).block();
		return mapper.mapperFixtur(fixtures);
	}

	/* ========================= EVENTS ========================= */

	@Cacheable(value = "fixtureEvents", key = "#fixtureId")
	public List<EventsDto> getEventsByFixtureId(String fixtureId) {

		List<Events> events = api.getEventsByFixtureId(fixtureId);
		if (events == null) return new ArrayList<>();

		List<EventsDto> dtoList = new ArrayList<>();

		for (Events e : events) {
			if (e == null) continue;

			EventsDto dto = new EventsDto();
			dto.setFixtureId(fixtureId);
			dto.setDetail(e.getDetail());
			dto.setType(e.getType());

			if (e.getTime() != null)
				dto.setElapsed(e.getTime().getElapsed());

			if (e.getPlayer() != null) {
				dto.setPlayerId(e.getPlayer().getId());
				dto.setPlayerName(e.getPlayer().getName());
			}

			if (e.getAssist() != null)
				dto.setAssist(e.getAssist().getName());

			if (e.getTeam() != null)
				dto.setTeamId(String.valueOf(e.getTeam().getId()));

			dtoList.add(dto);
		}

		return dtoList;
	}

	/* ========================= LINEUPS ========================= */

	@Cacheable(value = "fixtureLineups", key = "#fixtureId", unless = "#result == null || #result.isEmpty()")
	public List<Lineups> getLineupsByFixture(String fixtureId) {
	    List<Lineups> lineup = api.getLineupsByFixtureId(fixtureId);
	    if (lineup == null) return new ArrayList<>();

	    // 1. Tüm oyuncu id'lerini topla
	    List<Long> allPlayerIds = lineup.stream()
	        .flatMap(l -> l.getStartXI().stream())
	        .map(k -> k.getPlayer().getId())
	        .collect(Collectors.toList());
	    
	    List<Long> allsubstitutesIds = lineup.stream()
		        .flatMap(l -> l.getSubstitutes().stream())
		        .map(k -> k.getPlayer().getId())
		        .collect(Collectors.toList());

	    allPlayerIds.addAll(allsubstitutesIds);
	    
	    // 2. TEK sorguda hepsini çek
	    Map<Long, PlayerList> playerMap = playerRepository
	        .findAllByIdIn(allPlayerIds)
	        .stream()
	        .collect(Collectors.toMap(PlayerList::getId, p -> p));

	    // 3. Eksik oyuncuları bul, toplu kaydet
	    List<Long> missingIds = allPlayerIds.stream()
	        .filter(id -> !playerMap.containsKey(id))
	        .collect(Collectors.toList());

	    if (!missingIds.isEmpty()) {
	        List<PlayerList> newPlayers = missingIds.stream()
	            .map(id -> {
	                Player p = service.getPlayerById(id.toString()); // dış API
	                PlayerList pl = new PlayerList();
	                pl.setId(id);
	                pl.setName(p.getName());
	                pl.setPhotoUrl(p.getPhoto());
	                pl.setPosition(p.getPosition());
	                return pl;
	            })
	            .collect(Collectors.toList());

	        // TEK sorguda hepsini kaydet
	        playerRepository.saveAll(newPlayers);
	        newPlayers.forEach(p -> playerMap.put(p.getId(), p));
	    }

	    // 4. Photo'ları set et
	    for (Lineups l : lineup) {
	        for (StartXI k : l.getStartXI()) {
	            PlayerList p = playerMap.get(k.getPlayer().getId());
	            if (p != null) k.getPlayer().setPhoto(p.getPhotoUrl());
	        }
	        for (Substitute k : l.getSubstitutes()) {
	            PlayerList p = playerMap.get(k.getPlayer().getId());
	            if (p != null) k.getPlayer().setPhoto(p.getPhotoUrl());
	        }
	    }

	    return lineup;
	}

	/* ========================= STATISTICS ========================= */

	@Cacheable(value = "fixtureStatistics", key = "#fixtureId")
	public List<FixtureStatsDto> getFixtureStatisticsByFixtureId(String fixtureId) {

		List<TeamStatistics> stats = api.getStatisticByFixture(fixtureId);
		if (stats == null) return new ArrayList<>();

		return FixtureMappers.mapperStatisticsToFixtureStats(stats);
	}

	@Cacheable(value = "fixturePlayerStatistics", key = "#fixtureId")
	public List<PlayerStatisticDto> getFixturePlayerStatisticsByFixtureId(String fixtureId) {

		List<PlayersStatistics> stats = api.getPlayerStatisticsByFixture(fixtureId);
		if (stats == null) return new ArrayList<>();

		List<PlayerStatisticDto> list = new ArrayList<>();

		for (PlayersStatistics team : stats) {
			for (PlayerSPlayers p : team.getPlayers()) {
				PlayerStatisticDto dto = new PlayerStatisticDto();
				dto.setId(p.getPlayer().getId());
				dto.setName(p.getPlayer().getName());
				dto.setImage(p.getPlayer().getPhoto());
				dto.setPosition(p.getStatistics().getFirst().getGames().getPosition());
				dto.setRating(p.getStatistics().getFirst().getGames().getRating());
				list.add(dto);
			}
		}

		return list;
	}

	/* ========================= H2H ========================= */

	@Cacheable(value = "fixtureH2H", key = "#awayTeamId + '|' + #homeTeamId")
	public List<FixtureH2HDto> getH2HByTeamsId(String awayTeamId, String homeTeamId) {

		List<H2H> stat = api.getH2HByTeamsId(awayTeamId, homeTeamId);
		if (stat == null) return new ArrayList<>();
		System.out.print("ok");
		return FixtureMappers.mapperH2HDto(stat);
	}
	
	
}
