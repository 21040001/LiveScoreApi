package com.APi.LiveScore.model.fixturesModel;

import java.util.List;

public class TeamStatistics {

	private StatisticTeam team;
	private List<Static> statistics;

	public StatisticTeam getTeam() {
		return team;
	}

	public void setTeam(StatisticTeam team) {
		this.team = team;
	}

	public List<Static> getStatistics() {
		return statistics;
	}

	public void setStatistics(List<Static> statistics) {
		this.statistics = statistics;
	}

}

class StatisticTeam {
	private String id;
	private String name;
	private String logo;

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getLogo() {
		return logo;
	}

	public void setLogo(String logo) {
		this.logo = logo;
	}

}

