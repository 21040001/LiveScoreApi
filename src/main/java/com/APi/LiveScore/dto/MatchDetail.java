package com.APi.LiveScore.dto;

import java.util.List;

import com.APi.LiveScore.model.fixturesModel.Lineups;

public class MatchDetail {
	private String fixtureId;

	private List<PlayerStatisticDto> playerStatistics;

	private List<FixtureStatsDto> fixtureStats;

	private TeamSquadDto awaySquad;

	private TeamSquadDto homeSquad;

	private List<EventsDto> events;

	private FixtureInfoDto fixtureInfo;

	private List<Lineups> lineup;

	private List<FixtureH2HDto> h2h;

	public String getFixtureId() {
		return fixtureId;
	}

	public void setFixtureId(String fixtureId) {
		this.fixtureId = fixtureId;
	}

	public List<FixtureH2HDto> getH2h() {
		return h2h;
	}

	public void setH2h(List<FixtureH2HDto> h2h) {
		this.h2h = h2h;
	}

	public List<PlayerStatisticDto> getPlayerStatistics() {
		return playerStatistics;
	}

	public void setPlayerStatistics(List<PlayerStatisticDto> playerStatistics) {
		this.playerStatistics = playerStatistics;
	}

	public List<FixtureStatsDto> getFixtureStats() {
		return fixtureStats;
	}

	public void setFixtureStats(List<FixtureStatsDto> fixtureStats) {
		this.fixtureStats = fixtureStats;
	}

	public TeamSquadDto getAwaySquad() {
		return awaySquad;
	}

	public void setAwaySquad(TeamSquadDto awaySquad) {
		this.awaySquad = awaySquad;
	}

	public TeamSquadDto getHomeSquad() {
		return homeSquad;
	}

	public void setHomeSquad(TeamSquadDto homeSquad) {
		this.homeSquad = homeSquad;
	}

	

	public List<EventsDto> getEvents() {
		return events;
	}

	public void setEvents(List<EventsDto> events) {
		this.events = events;
	}

	public FixtureInfoDto getFixtureInfo() {
		return fixtureInfo;
	}

	public void setFixtureInfo(FixtureInfoDto fixtureInfo) {
		this.fixtureInfo = fixtureInfo;
	}

	public List<Lineups> getLineup() {
		return lineup;
	}

	public void setLineup(List<Lineups> lineup2) {
		this.lineup = lineup2;
	}


}
