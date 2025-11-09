package com.APi.LiveScore.model.fixturesModel;

import com.fasterxml.jackson.annotation.JsonProperty;

public class FixtureStatus {
	private String statu;
	@JsonProperty("long")
	private String longStatus;
	@JsonProperty("short")
	private String shortStatus;
	private Integer elapsed;
	private Integer extra;

	public String getStatu() {
		return statu;
	}

	public void setStatu(String statu) {
		this.statu = statu;
	}

	public String getLongStatus() {
		return longStatus;
	}

	public void setLongStatus(String longStatus) {
		this.longStatus = longStatus;
	}

	public String getShortStatus() {
		return shortStatus;
	}

	public void setShortStatus(String shortStatus) {
		this.shortStatus = shortStatus;
	}

	public Integer getElapsed() {
		return elapsed;
	}

	public void setElapsed(Integer elapsed) {
		this.elapsed = elapsed;
	}

	public Integer getExtra() {
		return extra;
	}

	public void setExtra(Integer extra) {
		this.extra = extra;
	}

}