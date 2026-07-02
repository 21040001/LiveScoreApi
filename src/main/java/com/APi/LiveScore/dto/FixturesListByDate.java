package com.APi.LiveScore.dto;

import org.springframework.stereotype.Component;

@Component
public class FixturesListByDate {

	private String id;
	private String homeClub;
	private String awayClub;
	private String league;
	private String leagueId;
	private Integer homeScore;
	private Integer awayScore;
	private String statu;
	private String country;
	private String flag;
	private Integer elapsed;
	private String round;
	private String homeLogo;
	private String awayLogo;
	private String date;
	private Integer homeTeamId;
	private Integer awayTeamId;
	private Integer extraTimeHomeScore;
	private Integer extraTimeAwayScore;
	private Integer penaltyHomeScore;
	private Integer penaltyAwayScore;

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getHomeClub() {
		return homeClub;
	}

	
	
	public String getCountry() {
		return country;
	}

	public void setCountry(String country) {
		this.country = country;
	}

	public String getFlag() {
		return flag;
	}

	public void setFlag(String flag) {
		this.flag = flag;
	}

	public void setHomeClub(String homeClub) {
		this.homeClub = homeClub;
	}

	
	public String getLeagueId() {
		return leagueId;
	}

	public void setLeagueId(String leagueId) {
		this.leagueId = leagueId;
	}

	public String getDate() {
		return date;
	}

	public void setDate(String date) {
		this.date = date;
	}

	public String getAwayClub() {
		return awayClub;
	}

	public Integer getExtraTimeHomeScore() {
		return extraTimeHomeScore;
	}

	public void setExtraTimeHomeScore(Integer extraTimeHomeScore) {
		this.extraTimeHomeScore = extraTimeHomeScore;
	}

	public Integer getExtraTimeAwayScore() {
		return extraTimeAwayScore;
	}

	public void setExtraTimeAwayScore(Integer extraTimeAwayScore) {
		this.extraTimeAwayScore = extraTimeAwayScore;
	}

	public Integer getPenaltyHomeScore() {
		return penaltyHomeScore;
	}

	public void setPenaltyHomeScore(Integer penaltyHomeScore) {
		this.penaltyHomeScore = penaltyHomeScore;
	}

	public Integer getPenaltyAwayScore() {
		return penaltyAwayScore;
	}

	public void setPenaltyAwayScore(Integer penaltyAwayScore) {
		this.penaltyAwayScore = penaltyAwayScore;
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
