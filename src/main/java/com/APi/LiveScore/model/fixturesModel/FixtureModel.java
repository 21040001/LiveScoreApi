package com.APi.LiveScore.model.fixturesModel;

public class FixtureModel{
	private Fixture fixture;
	private FixtureLeague league;
	private TeamsFixture teams;
	private Home goals;
	private Score score;

	public Fixture getFixture() {
		return fixture;
	}

	public void setFixture(Fixture fixture) {
		this.fixture = fixture;
	}

	public FixtureLeague getLeague() {
		return league;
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
