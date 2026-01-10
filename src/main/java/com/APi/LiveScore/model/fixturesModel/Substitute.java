package com.APi.LiveScore.model.fixturesModel;

import com.fasterxml.jackson.annotation.JsonProperty;

public class Substitute {
    
    @JsonProperty("player")
    private LineupPlayer player;

    public LineupPlayer getPlayer() {
        return player;
    }

    public void setPlayer(LineupPlayer player) {
        this.player = player;
    }
}