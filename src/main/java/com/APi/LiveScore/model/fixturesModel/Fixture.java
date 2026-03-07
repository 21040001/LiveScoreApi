package com.APi.LiveScore.model.fixturesModel;

public class Fixture {

	private String id;
	private String referee;
	private String timezone;
	private String date;
	private String timestamp;
	private PeriodsFixture periods;
	private VenueFixture venue;
	private FixtureStatus status;

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getReferee() {
		return referee;
	}

	public void setReferee(String referee) {
		this.referee = referee;
	}

	public String getTimezone() {
		return timezone;
	}

	public void setTimezone(String timezone) {
		this.timezone = timezone;
	}

	public String getDate() {
		return date;
	}

	public void setDate(String date) {
		this.date = date;
	}

	public String getTimestamp() {
		return timestamp;
	}

	public void setTimestamp(String timestamp) {
		this.timestamp = timestamp;
	}

	public PeriodsFixture getPeriods() {
		return periods;
	}

	public void setPeriods(PeriodsFixture periods) {
		this.periods = periods;
	}

	public VenueFixture getVenue() {
		return venue;
	}

	public void setVenue(VenueFixture venue) {
		this.venue = venue;
	}

	public FixtureStatus getStatus() {
		return status;
	}

	public void setStatus(FixtureStatus status) {
		this.status = status;
	}

}



