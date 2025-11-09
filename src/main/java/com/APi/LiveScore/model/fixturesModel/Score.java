package com.APi.LiveScore.model.fixturesModel;

public class Score {

	private Home halfTime;
	private Home fullTime;
	private Home extraTime;
	private Home penalty;

	public Home getHalfTime() {
		return halfTime;
	}

	public void setHalfTime(Home halfTime) {
		this.halfTime = halfTime;
	}

	public Home getFullTime() {
		return fullTime;
	}

	public void setFullTime(Home fullTime) {
		this.fullTime = fullTime;
	}

	public Home getExtraTime() {
		return extraTime;
	}

	public void setExtraTime(Home extraTime) {
		this.extraTime = extraTime;
	}

	public Home getPenalty() {
		return penalty;
	}

	public void setPenalty(Home penalty) {
		this.penalty = penalty;
	}

}

