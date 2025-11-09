package com.APi.LiveScore.model.league;

import com.APi.LiveScore.model.Country;

public class Leagues {

	private League lig;
	
	private Country country;
	
	private Seasons seasons;

	public League getLig() {
		return lig;
	}

	public void setLig(League lig) {
		this.lig = lig;
	}

	public Country getCountry() {
		return country;
	}

	public void setCountry(Country country) {
		this.country = country;
	}

	public Seasons getSeasons() {
		return seasons;
	}

	public void setSeasons(Seasons seasons) {
		this.seasons = seasons;
	}
	
	
}
