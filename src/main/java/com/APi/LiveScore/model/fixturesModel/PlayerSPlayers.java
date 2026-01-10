package com.APi.LiveScore.model.fixturesModel;

import java.util.List;

public class PlayerSPlayers {
    private PlayerSPlayer player;
    private List<PlayerStatistics> statistics; // "statistic" -> "statistics" ve List yapıldı

    public PlayerSPlayer getPlayer() {
        return player;
    }

    public void setPlayer(PlayerSPlayer player) {
        this.player = player;
    }

    public List<PlayerStatistics> getStatistics() {
        return statistics;
    }

    public void setStatistics(List<PlayerStatistics> statistics) {
        this.statistics = statistics;
    }
}
