package com.APi.LiveScore.dto;

import org.springframework.stereotype.Component;

@Component
public class FixturesListByDate {

	private Long id;
	private String homeClub;
	private String awayClub;
	private String league;
	private Integer homeScore;
	private Integer awayScore;
	private String statu;
	private Integer elapsed;
	private String round;
	private String homeLogo;
	private String awayLogo;
	private String date;
	private Integer homeTeamId;
	private Integer awayTeamId;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getHomeClub() {
		return homeClub;
	}

	public void setHomeClub(String homeClub) {
		this.homeClub = homeClub;
	}

	
	public String getTime() {
		return date;
	}

	public void setTime(String time) {
		this.date = time;
	}

	public String getAwayClub() {
		return awayClub;
	}

	public void setAwayClub(String awayClub) {
		this.awayClub = awayClub;
	}

	public String getLeague() {
		return league;
	}

	public void setLeague(String league) {
		this.league = league;
	}

	public Integer getHomeScore() {
		return homeScore;
	}

	public void setHomeScore(Integer homeScore) {
		this.homeScore = homeScore;
	}

	public Integer getAwayScore() {
		return awayScore;
	}

	public void setAwayScore(Integer awayScore) {
		this.awayScore = awayScore;
	}

	public String getStatu() {
		return statu;
	}

	public void setStatu(String statu) {
		this.statu = statu;
	}

	public Integer getElapsed() {
		return elapsed;
	}

	public void setElapsed(Integer elapsed) {
		this.elapsed = elapsed;
	}

	public String getRound() {
		return round;
	}

	public void setRound(String round) {
		this.round = round;
	}

	public String getHomeLogo() {
		return homeLogo;
	}

	public void setHomeLogo(String homeLogo) {
		this.homeLogo = homeLogo;
	}

	public String getAwayLogo() {
		return awayLogo;
	}

	public void setAwayLogo(String awayLogo) {
		this.awayLogo = awayLogo;
	}

	public Integer getHomeTeamId() {
		return homeTeamId;
	}

	public void setHomeTeamId(Integer homeTeamId) {
		this.homeTeamId = homeTeamId;
	}

	public Integer getAwayTeamId() {
		return awayTeamId;
	}

	public void setAwayTeamId(Integer awayTeamId) {
		this.awayTeamId = awayTeamId;
	}
	
	

}
