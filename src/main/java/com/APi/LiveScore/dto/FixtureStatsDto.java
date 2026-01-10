package com.APi.LiveScore.dto;

public class FixtureStatsDto {
	private String title;
	private Object homeValue;
	private Object awayValue;

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public Object getHomeValue() {
		return homeValue;
	}

	public void setHomeValue(Object homeValue) {
		this.homeValue = homeValue;
	}

	public Object getAwayValue() {
		return awayValue;
	}

	public void setAwayValue(Object awayValue) {
		this.awayValue = awayValue;
	}

}