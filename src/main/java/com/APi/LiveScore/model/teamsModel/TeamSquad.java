package com.APi.LiveScore.model.teamsModel;

import java.util.List;

import com.APi.LiveScore.model.fixturesModel.EventTeam;
import com.APi.LiveScore.model.playerAndCoach.Player;

public class TeamSquad {

	private EventTeam team;
	private List<Player> players;

	public EventTeam getTeam() {
		return team;
	}

	public void setTeam(EventTeam team) {
		this.team = team;
	}

	public List<Player> getPlayers() {
		return players;
	}

	public void setPlayers(List<Player> players) {
		this.players = players;
	}

}
