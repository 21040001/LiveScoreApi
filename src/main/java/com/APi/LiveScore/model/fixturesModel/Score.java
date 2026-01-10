package com.APi.LiveScore.model.fixturesModel;

public class Score {

	private Home halftime;
	private Home fulltime;
	private Home extratime;
	private Home penalty;

	public Home getHalftime() {
		return halftime;
	}

	public void setHalftime(Home halftime) {
		this.halftime = halftime;
	}

	public Home getFulltime() {
		return fulltime;
	}

	public void setFulltime(Home fulltime) {
		this.fulltime = fulltime;
	}

	public Home getExtratime() {
		return extratime;
	}

	public void setExtratime(Home extratime) {
		this.extratime = extratime;
	}

	public Home getPenalty() {
		return penalty;
	}

	public void setPenalty(Home penalty) {
		this.penalty = penalty;
	}

}
