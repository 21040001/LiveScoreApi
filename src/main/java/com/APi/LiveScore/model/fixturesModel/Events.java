package com.APi.LiveScore.model.fixturesModel;

public class Events {
	private EventTime time;
	private EventTeam team;
	private EventPlayer player;
	private EventPlayer assist;
	private String type;
	private String detail;
	private String comments;

	public EventTime getTime() {
		return time;
	}

	public void setTime(EventTime time) {
		this.time = time;
	}

	public EventTeam getTeam() {
		return team;
	}

	public void setTeam(EventTeam team) {
		this.team = team;
	}

	public EventPlayer getPlayer() {
		return player;
	}

	public void setPlayer(EventPlayer player) {
		this.player = player;
	}

	public EventPlayer getAssist() {
		return assist;
	}

	public void setAssist(EventPlayer assist) {
		this.assist = assist;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getDetail() {
		return detail;
	}

	public void setDetail(String detail) {
		this.detail = detail;
	}

	public String getComments() {
		return comments;
	}

	public void setComments(String comments) {
		this.comments = comments;
	}

}

class EventTime {
	private int elapsed;
	private String exta;

	public int getElapsed() {
		return elapsed;
	}

	public void setElapsed(int elapsed) {
		this.elapsed = elapsed;
	}

	public String getExta() {
		return exta;
	}

	public void setExta(String exta) {
		this.exta = exta;
	}

}

class EventTeam {
	private int id;
	private String name;
	private String logo;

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

}

class EventPlayer {
	private int id;
	private String name;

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

}