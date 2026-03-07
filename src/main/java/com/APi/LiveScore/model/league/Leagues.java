package com.APi.LiveScore.model.league;

import java.util.List;

import com.APi.LiveScore.model.Country;

public class Leagues {

	private League league;
	
	private Country country;
	
	private List<Seasons> seasons;

	

	public League getLeague() {
		return league;
	}

	public void setLeague(League league) {
		this.league = league;
	}

	public Country getCountry() {
		return country;
	}

	public void setCountry(Country country) {
		this.country = country;
	}

	public List<Seasons> getSeasons() {
		return seasons;
	}

	public void setSeasons(List<Seasons> seasons) {
		this.seasons = seasons;
	}

}
