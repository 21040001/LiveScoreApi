package com.APi.LiveScore.dto;

public class FixtureH2HDto {
	private String fixtureId;
	private String homeClub;
	private String awayClub;
	private String date;
	private int awayScore;
	private int homeScore;
	private String awayClubLogo;
	private String homeClubLogo;

	public String getFixtureId() {
		return fixtureId;
	}

	public void setFixtureId(String fixtureId) {
		this.fixtureId = fixtureId;
	}

	public String getHomeClub() {
		return homeClub;
	}

	public void setHomeClub(String homeClub) {
		this.homeClub = homeClub;
	}

	public String getAwayClub() {
		return awayClub;
	}

	public void setAwayClub(String awayClub) {
		this.awayClub = awayClub;
	}

	public String getDate() {
		return date;
	}

	public void setDate(String date) {
		this.date = date;
	}

	public int getAwayScore() {
		return awayScore;
	}

	public void setAwayScore(int awayScore) {
		this.awayScore = awayScore;
	}

	public int getHomeScore() {
		return homeScore;
	}

	public void setHomeScore(int homeScore) {
		this.homeScore = homeScore;
	}

	public String getAwayClubLogo() {
		return awayClubLogo;
	}

	public void setAwayClubLogo(String awayClubLogo) {
		this.awayClubLogo = awayClubLogo;
	}

	public String getHomeClubLogo() {
		return homeClubLogo;
	}

	public void setHomeClubLogo(String homeClubLogo) {
		this.homeClubLogo = homeClubLogo;
	}

}


