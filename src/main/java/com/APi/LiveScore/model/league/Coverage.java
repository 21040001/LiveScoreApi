package com.APi.LiveScore.model.league;

public class Coverage {
	private Fixtures fixes;
	private Boolean standings;
	private Boolean players;
	private Boolean top_scorers;
	private Boolean top_assists;
	private Boolean top_cards;
	private Boolean injuries;
	private Boolean predictions;
	private Boolean odds;

	public Fixtures getFixes() {
		return fixes;
	}

	public void setFixes(Fixtures fixes) {
		this.fixes = fixes;
	}

	public Boolean getStandings() {
		return standings;
	}

	public void setStandings(Boolean standings) {
		this.standings = standings;
	}

	public Boolean getPlayers() {
		return players;
	}

	public void setPlayers(Boolean players) {
		this.players = players;
	}

	public Boolean getTop_scorers() {
		return top_scorers;
	}

	public void setTop_scorers(Boolean top_scorers) {
		this.top_scorers = top_scorers;
	}

	public Boolean getTop_assists() {
		return top_assists;
	}

	public void setTop_assists(Boolean top_assists) {
		this.top_assists = top_assists;
	}

	public Boolean getTop_cards() {
		return top_cards;
	}

	public void setTop_cards(Boolean top_cards) {
		this.top_cards = top_cards;
	}

	public Boolean getInjuries() {
		return injuries;
	}

	public void setInjuries(Boolean injuries) {
		this.injuries = injuries;
	}

	public Boolean getPredictions() {
		return predictions;
	}

	public void setPredictions(Boolean predictions) {
		this.predictions = predictions;
	}

	public Boolean getOdds() {
		return odds;
	}

	public void setOdds(Boolean odds) {
		this.odds = odds;
	}

}
