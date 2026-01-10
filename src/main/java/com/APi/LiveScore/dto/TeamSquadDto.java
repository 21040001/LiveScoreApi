package com.APi.LiveScore.dto;

import java.util.List;

public class TeamSquadDto {
	private String teamId;
	private String teamName;
	private String logo;
	private List<PlayerDto> squad;
	public String getTeamId() {
		return teamId;
	}
	public void setTeamId(String teamId) {
		this.teamId = teamId;
	}
	public String getTeamName() {
		return teamName;
	}
	public void setTeamName(String teamName) {
		this.teamName = teamName;
	}
	public String getLogo() {
		return logo;
	}
	public void setLogo(String logo) {
		this.logo = logo;
	}
	public List<PlayerDto> getSquad() {
		return squad;
	}
	public void setSquad(List<PlayerDto> squad) {
		this.squad = squad;
	}


}
