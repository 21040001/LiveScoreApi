package com.APi.LiveScore.model.fixturesModel;

import java.util.List;

public class FixtureModel{
	private Fixture fixture;
	private FixtureLeague league;
	private TeamsFixture teams;
	private Home goals;
	private Score score;
	private List<Events> events;

	public Fixture getFixture() {
		return fixture;
	}

	public void setFixture(Fixture fixture) {
		this.fixture = fixture;
	}

	public FixtureLeague getLeague() {
		return league;
	}

	public List<Events> getEvents() {
		return events;
	}

	public void setEvents(List<Events> events) {
		this.events = events;
	}

	public void setLeague(FixtureLeague league) {
		this.league = league;
	}

	public TeamsFixture getTeams() {
		return teams;
	}

	public void setTeams(TeamsFixture teams) {
		this.teams = teams;
	}

	public Home getGoals() {
		return goals;
	}

	public void setGoals(Home goals) {
		this.goals = goals;
	}

	public Score getScore() {
		return score;
	}

	public void setScore(Score score) {
		this.score = score;
	}

}
