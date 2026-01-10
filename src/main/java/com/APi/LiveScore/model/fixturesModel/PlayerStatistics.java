package com.APi.LiveScore.model.fixturesModel;

public class PlayerStatistics {
    private PlayerSGames games;
    private Integer offsides;
    private PlayerSShots shots;
    private PlayerSGoals goals;
    private PlayerSPasses passes;
    private PlayerSTackles tackles; // "tackless" -> "tackles" JSON ile uyumlu
    private PlayerSDuels duels;
    private PlayerSDribbles dribbles; // "dribles" -> "dribbles" JSON ile uyumlu
    private PlayerSFouls fouls;
    private PlayerSCards cards;
    private PlayerSPenalty penalty;

    public PlayerSGames getGames() {
        return games;
    }

    public void setGames(PlayerSGames games) {
        this.games = games;
    }

    public Integer getOffsides() {
        return offsides;
    }

    public void setOffsides(Integer offsides) {
        this.offsides = offsides;
    }

    public PlayerSShots getShots() {
        return shots;
    }

    public void setShots(PlayerSShots shots) {
        this.shots = shots;
    }

    public PlayerSGoals getGoals() {
        return goals;
    }

    public void setGoals(PlayerSGoals goals) {
        this.goals = goals;
    }

    public PlayerSPasses getPasses() {
        return passes;
    }

    public void setPasses(PlayerSPasses passes) {
        this.passes = passes;
    }

    public PlayerSTackles getTackles() {
        return tackles;
    }

    public void setTackles(PlayerSTackles tackles) {
        this.tackles = tackles;
    }

    public PlayerSDuels getDuels() {
        return duels;
    }

    public void setDuels(PlayerSDuels duels) {
        this.duels = duels;
    }

    public PlayerSDribbles getDribbles() {
        return dribbles;
    }

    public void setDribbles(PlayerSDribbles dribbles) {
        this.dribbles = dribbles;
    }

    public PlayerSFouls getFouls() {
        return fouls;
    }

    public void setFouls(PlayerSFouls fouls) {
        this.fouls = fouls;
    }

    public PlayerSCards getCards() {
        return cards;
    }

    public void setCards(PlayerSCards cards) {
        this.cards = cards;
    }

    public PlayerSPenalty getPenalty() {
        return penalty;
    }

    public void setPenalty(PlayerSPenalty penalty) {
        this.penalty = penalty;
    }
}

