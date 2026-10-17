package com.APi.LiveScore.service.controllerService;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;
import com.APi.LiveScore.model.fixturesModel.LineupPlayer;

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

	static final String PLAYER_PHOTO_URL = "https://media.api-sports.io/football/players/%d.png";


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
	   @Cacheable(value = "lastFixtureResults", key = "#teamId + '|' + #season + '|' + #leagueId + '|' + #countLastes")
	   public List<FixtureModel> getLastFixturesResults(String teamId, int season, String leagueId, int countLastes) { 
		return api.getLastFixturesByTeamId(teamId, season, leagueId, countLastes); 
		}

	@Cacheable(value = "fixtureById", key = "#id + '|' + #timezone", cacheManager = "fixtureCacheManager")
	public FixtureModel getFixtureById(String id, String timezone) {
		return api.getFixtureById(id, timezone).block();
	}

	@Cacheable(
		value = "fixturesByLeagueRange",
		key = "#id + '|' + #season"
	)
	public List<FixturesListByDate> getFixtureByLeague(
			int id, int season) {

		List<FixtureModel> fixtures =
				api.getFixtureByLeague(id, season).block();
		return mapper.mapperFixtur(fixtures);
	}
	
	@Cacheable(
			value = "nextFiveFixturesByLeagueRange",
			key = "#id + '|' + #season"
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
		if (lineup == null || lineup.isEmpty()) return new ArrayList<>();

		List<LineupPlayer> allPlayers = lineup.stream()
				.flatMap(l -> Stream.concat(
						Optional.ofNullable(l.getStartXI()).orElse(List.of()).stream().map(StartXI::getPlayer),
						Optional.ofNullable(l.getSubstitutes()).orElse(List.of()).stream().map(Substitute::getPlayer)))
				.filter(Objects::nonNull)
				.collect(Collectors.toList());

		for (LineupPlayer p : allPlayers) {
			if (p.getId() != null) p.setPhoto(String.format(PLAYER_PHOTO_URL, p.getId()));
		}

		try {
			List<Long> ids = allPlayers.stream()
					.map(LineupPlayer::getId)
					.filter(Objects::nonNull)
					.distinct()
					.collect(Collectors.toList());

			if (!ids.isEmpty()) {
				Map<Long, PlayerList> playerMap = playerRepository.findAllByIdIn(new ArrayList<>(ids))
						.stream()
						.collect(Collectors.toMap(PlayerList::getId, p -> p, (a, b) -> a));

				Map<Long, PlayerList> newPlayers = new LinkedHashMap<>();
				for (LineupPlayer p : allPlayers) {
					Long id = p.getId();
					if (id == null || playerMap.containsKey(id) || newPlayers.containsKey(id)) continue;
					PlayerList pl = new PlayerList();
					pl.setId(id);
					pl.setName(p.getName());
					pl.setPhotoUrl(p.getPhoto());
					pl.setPosition(p.getPosition());
					newPlayers.put(id, pl);
				}
				if (!newPlayers.isEmpty()) playerRepository.saveAll(newPlayers.values());

				for (LineupPlayer p : allPlayers) {
					PlayerList pl = p.getId() == null ? null : playerMap.get(p.getId());
					if (pl != null && pl.getPhotoUrl() != null && !pl.getPhotoUrl().isBlank()) {
						p.setPhoto(pl.getPhotoUrl());
					}
				}
			}
		} catch (Exception e) {
			System.err.println("Lineup player sync failed for fixture " + fixtureId + ": " + e.getMessage());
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
