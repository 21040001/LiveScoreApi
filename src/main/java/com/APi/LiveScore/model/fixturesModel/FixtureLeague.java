package com.APi.LiveScore.model.fixturesModel;

public class FixtureLeague {
	private Integer id;
	private String name;
	private String country;
	private String logo;
	private String flag;
	private Integer season;
	private String round;
	private boolean standings;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getCountry() {
		return country;
	}

	public void setCountry(String country) {
		this.country = country;
	}

	public String getLogo() {
		return logo;
	}

	public void setLogo(String logo) {
		this.logo = logo;
	}

	public String getFlag() {
		return flag;
	}

	public void setFlag(String flag) {
		this.flag = flag;
	}

	public Integer getSeason() {
		return season;
	}

	public void setSeason(Integer season) {
		this.season = season;
	}

	public String getRound() {
		return round;
	}

	public void setRound(String round) {
		this.round = round;
	}

	public boolean isStandings() {
		return standings;
	}

	public void setStandings(boolean standings) {
		this.standings = standings;
	}

}
