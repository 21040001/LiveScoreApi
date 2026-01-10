package com.APi.LiveScore.dto;

import java.util.List;

public class FixtureInfoDto {
	private String stadium; 
	private String statu; 
	private String awayCoach; 
	private String homeCoach; 
	private String venueCapacity; 
	private String time; 
	private String awayAgeAverange; 
	private String homeAgeAverange; 
	private String awayHeightAverange; 
	private String homeHeightAverange; 
	private List<String> awayLastFiveMatches; //
	private List<String> homeLastFiveMatches; //
	public String getStadium() {
		return stadium;
	}
	public void setStadium(String stadium) {
		this.stadium = stadium;
	}
	public String getStatu() {
		return statu;
	}
	public void setStatu(String statu) {
		this.statu = statu;
	}
	public String getAwayCoach() {
		return awayCoach;
	}
	public void setAwayCoach(String awayCoach) {
		this.awayCoach = awayCoach;
	}
	public String getHomeCoach() {
		return homeCoach;
	}
	public void setHomeCoach(String homeCoach) {
		this.homeCoach = homeCoach;
	}
	public String getVenueCapacity() {
		return venueCapacity;
	}
	public void setVenueCapacity(String venueCapacity) {
		this.venueCapacity = venueCapacity;
	}
	public String getTime() {
		return time;
	}
	public void setTime(String time) {
		this.time = time;
	}
	public String getAwayAgeAverange() {
		return awayAgeAverange;
	}
	public void setAwayAgeAverange(String awayAgeAverange) {
		this.awayAgeAverange = awayAgeAverange;
	}
	public String getHomeAgeAverange() {
		return homeAgeAverange;
	}
	public void setHomeAgeAverange(String homeAgeAverange) {
		this.homeAgeAverange = homeAgeAverange;
	}
	public String getAwayHeightAverange() {
		return awayHeightAverange;
	}
	public void setAwayHeightAverange(String awayHeightAverange) {
		this.awayHeightAverange = awayHeightAverange;
	}
	public String getHomeHeightAverange() {
		return homeHeightAverange;
	}
	public void setHomeHeightAverange(String homeHeightAverange) {
		this.homeHeightAverange = homeHeightAverange;
	}
	public List<String> getAwayLastFiveMatches() {
		return awayLastFiveMatches;
	}
	public void setAwayLastFiveMatches(List<String> awayLastFiveMatches) {
		this.awayLastFiveMatches = awayLastFiveMatches;
	}
	public List<String> getHomeLastFiveMatches() {
		return homeLastFiveMatches;
	}
	public void setHomeLastFiveMatches(List<String> homeLastFiveMatches) {
		this.homeLastFiveMatches = homeLastFiveMatches;
	}

	

}




