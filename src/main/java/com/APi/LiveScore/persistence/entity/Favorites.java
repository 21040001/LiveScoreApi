package com.APi.LiveScore.persistence.entity;

import java.util.List;

import jakarta.persistence.*;
import jakarta.persistence.Id;
@Entity
public class Favorites {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // TAKIMLAR İÇİN AYRI TABLO
    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
        name = "favorites_teams",
        joinColumns = @JoinColumn(name = "favorites_id"),
        inverseJoinColumns = @JoinColumn(name = "teams_id")
    )
    private List<TeamJson> teams;

    // OYUNCULAR İÇİN AYRI TABLO
    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
        name = "favorites_players",
        joinColumns = @JoinColumn(name = "favorites_id"),
        inverseJoinColumns = @JoinColumn(name = "players_id")
    )
    private List<PlayerJson> players;
    
    // LİGLER İÇİN AYRI TABLO
    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
        name = "favorites_leagues",
        joinColumns = @JoinColumn(name = "favorites_id"),
        inverseJoinColumns = @JoinColumn(name = "league_id")
    )
    private List<LeagueList> leagues;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public List<TeamJson> getTeams() {
		return teams;
	}

	public void setTeams(List<TeamJson> teams) {
		this.teams = teams;
	}

	public List<PlayerJson> getPlayers() {
		return players;
	}

	public void setPlayers(List<PlayerJson> players) {
		this.players = players;
	}

	public List<LeagueList> getLeagues() {
		return leagues;
	}

	public void setLeagues(List<LeagueList> leagues) {
		this.leagues = leagues;
	}

    // Getter ve Setterlar...
    
    
}