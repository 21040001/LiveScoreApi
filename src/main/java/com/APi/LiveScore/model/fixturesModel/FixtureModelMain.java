package com.APi.LiveScore.model.fixturesModel;

import com.APi.LiveScore.model.fixturesModel.*;

public class FixtureModelMain {

	private Fixture fixture;
	private FixtureLeague league;
	private TeamsFixture teams;
	private Home goals;
	private Score score;
	private Events event;
	private Lineups lineup;
	private TeamStatistics teamStatistic;
	private PlayersStatistics playerStatistic;	
	
	public Events getEvent() {
		return event;
	}

	public void setEvent(Events event) {
		this.event = event;
	}

	public Lineups getLineup() {
		return lineup;
	}

	public void setLineup(Lineups lineup) {
		this.lineup = lineup;
	}

	public TeamStatistics getTeamStatistic() {
		return teamStatistic;
	}

	public void setTeamStatistic(TeamStatistics teamStatistic) {
		this.teamStatistic = teamStatistic;
	}

	public PlayersStatistics getPlayerStatistic() {
		return playerStatistic;
	}

	public void setPlayerStatistic(PlayersStatistics playerStatistic) {
		this.playerStatistic = playerStatistic;
	}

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
