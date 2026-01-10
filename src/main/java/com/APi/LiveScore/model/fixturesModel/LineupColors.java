package com.APi.LiveScore.model.fixturesModel;

import com.fasterxml.jackson.annotation.JsonProperty;

public class LineupColors {
    
    @JsonProperty("player")
    private LineupColor player;
    
    @JsonProperty("goalkeeper")
    private LineupColor goalkeeper;

    // Getters and Setters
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