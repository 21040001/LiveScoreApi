package com.APi.LiveScore.model.fixturesModel;

import java.util.List;

public class Lineups {
	private LineupTeam team;
	private String formation;
	private List<LineupPlayer> startXI;
	private List<LineupPlayer> substitutes;
	private LineupCoach coach;

	public LineupTeam getTeam() {
		return team;
	}

	public void setTeam(LineupTeam team) {
		this.team = team;
	}

	public String getFormation() {
		return formation;
	}

	public void setFormation(String formation) {
		this.formation = formation;
	}

	public List<LineupPlayer> getStartXI() {
		return startXI;
	}

	public void setStartXI(List<LineupPlayer> startXI) {
		this.startXI = startXI;
	}

	public List<LineupPlayer> getSubstitutes() {
		return substitutes;
	}

	public void setSubstitutes(List<LineupPlayer> substitutes) {
		this.substitutes = substitutes;
	}

	public LineupCoach getCoach() {
		return coach;
	}

	public void setCoach(LineupCoach coach) {
		this.coach = coach;
	}

}

class LineupCoach {
	private long id;
	private String name;
	private String photo;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getPhoto() {
		return photo;
	}

	public void setPhoto(String photo) {
		this.photo = photo;
	}

}

class LineupTeam {
	private int id;
	private String name;
	private String logo;
	private LineupColors colors;

	public int getId() {
		return id;
	}

	public void setId(int id) {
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

	public LineupColors getColors() {
		return colors;
	}

	public void setColors(LineupColors colors) {
		this.colors = colors;
	}

}

class LineupPlayer {
	private long id;
	private String name;
	private int numebr;
	private char pos;
	private String grid;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public int getNumebr() {
		return numebr;
	}

	public void setNumebr(int numebr) {
		this.numebr = numebr;
	}

	public char getPos() {
		return pos;
	}

	public void setPos(char pos) {
		this.pos = pos;
	}

	public String getGrid() {
		return grid;
	}

	public void setGrid(String grid) {
		this.grid = grid;
	}

}

class LineupColors {
	private LineupColor player;
	private LineupColor goalkeeper;

	public LineupColor getPlayer() {
		return player;
	}

	public void setPlayer(LineupColor player) {
		this.player = player;
	}

	public LineupColor getGoalkeeper() {
		return goalkeeper;
	}

	public void setGoalkeeper(LineupColor goalkeeper) {
		this.goalkeeper = goalkeeper;
	}

}

class LineupColor {
	private String primary;
	private String number;
	private String border;

	public String getPrimary() {
		return primary;
	}

	public void setPrimary(String primary) {
		this.primary = primary;
	}

	public String getNumber() {
		return number;
	}

	public void setNumber(String number) {
		this.number = number;
	}

	public String getBorder() {
		return border;
	}

	public void setBorder(String border) {
		this.border = border;
	}

}