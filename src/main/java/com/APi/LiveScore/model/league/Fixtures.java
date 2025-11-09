package com.APi.LiveScore.model.league;


//bir ligin Fixtruelerine erisebilirlikni ko'rsatidi Lig Obyecti uchun
public class Fixtures {
	private Boolean events;
	private Boolean lineups;
	private Boolean statistics_fixtures;
	private Boolean statistics_players;
	
	public Boolean getEvents() {
		return events;
	}
	public void setEvents(Boolean events) {
		this.events = events;
	}
	public Boolean getLineups() {
		return lineups;
	}
	public void setLineups(Boolean lineups) {
		this.lineups = lineups;
	}
	public Boolean getStatistics_fixtures() {
		return statistics_fixtures;
	}
	public void setStatistics_fixtures(Boolean statistics_fixtures) {
		this.statistics_fixtures = statistics_fixtures;
	}
	public Boolean getStatistics_players() {
		return statistics_players;
	}
	public void setStatistics_players(Boolean statistics_players) {
		this.statistics_players = statistics_players;
	}
	
	
}
