package com.APi.LiveScore.model.fixturesModel;

import java.util.List;

public class PlayersStatistics {
    private PlayerSTeam team;
    private List<PlayerSPlayers> players;

    public PlayerSTeam getTeam() {
        return team;
    }

    public void setTeam(PlayerSTeam team) {
        this.team = team;
    }

    public List<PlayerSPlayers> getPlayers() {
        return players;
    }

    public void setPlayers(List<PlayerSPlayers> players) {
        this.players = players;
    }
}

class PlayerSTeam {
    private long id;
    private String name;
    private String logo;
    private String update; // "updates" -> "update" JSON ile uyumlu

    public long getId() {
        return id;
    }

    public void setId(long id) {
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

    public String getUpdate() {
        return update;
    }

    public void setUpdate(String update) {
        this.update = update;
    }
}


class PlayerSShots {
    private Integer total; // int -> Integer
    private Integer on;    // int -> Integer

    public Integer getTotal() {
        return total;
    }

    public void setTotal(Integer total) {
        this.total = total;
    }

    public Integer getOn() {
        return on;
    }

    public void setOn(Integer on) {
        this.on = on;
    }
}

class PlayerSGoals {
    private Integer total;    // int -> Integer
    private Integer conceded; // int -> Integer
    private Integer assists;  // int -> Integer
    private Integer saves;    // int -> Integer

    public Integer getTotal() {
        return total;
    }

    public void setTotal(Integer total) {
        this.total = total;
    }

    public Integer getConceded() {
        return conceded;
    }

    public void setConceded(Integer conceded) {
        this.conceded = conceded;
    }

    public Integer getAssists() {
        return assists;
    }

    public void setAssists(Integer assists) {
        this.assists = assists;
    }

    public Integer getSaves() {
        return saves;
    }

    public void setSaves(Integer saves) {
        this.saves = saves;
    }
}

class PlayerSPasses {
    private Integer total; // int -> Integer
    private Integer key;   // int -> Integer
    private String accuracy;

    public Integer getTotal() {
        return total;
    }

    public void setTotal(Integer total) {
        this.total = total;
    }

    public Integer getKey() {
        return key;
    }

    public void setKey(Integer key) {
        this.key = key;
    }

    public String getAccuracy() {
        return accuracy;
    }

    public void setAccuracy(String accuracy) {
        this.accuracy = accuracy;
    }
}

class PlayerSTackles {
    private Integer total;         // int -> Integer
    private Integer blocks;        // int -> Integer
    private Integer interceptions; // int -> Integer

    public Integer getTotal() {
        return total;
    }

    public void setTotal(Integer total) {
        this.total = total;
    }

    public Integer getBlocks() {
        return blocks;
    }

    public void setBlocks(Integer blocks) {
        this.blocks = blocks;
    }

    public Integer getInterceptions() {
        return interceptions;
    }

    public void setInterceptions(Integer interceptions) {
        this.interceptions = interceptions;
    }
}

class PlayerSDuels {
    private Integer total; // int -> Integer
    private Integer won;   // int -> Integer

    public Integer getTotal() {
        return total;
    }

    public void setTotal(Integer total) {
        this.total = total;
    }

    public Integer getWon() {
        return won;
    }

    public void setWon(Integer won) {
        this.won = won;
    }
}

class PlayerSDribbles { // "PlayerSDribles" -> "PlayerSDribbles"
    private Integer attempts; // "attemps" -> "attempts"
    private Integer success;
    private Integer past;     // "pass" -> "past" JSON ile uyumlu

    public Integer getAttempts() {
        return attempts;
    }

    public void setAttempts(Integer attempts) {
        this.attempts = attempts;
    }

    public Integer getSuccess() {
        return success;
    }

    public void setSuccess(Integer success) {
        this.success = success;
    }

    public Integer getPast() {
        return past;
    }

    public void setPast(Integer past) {
        this.past = past;
    }
}

class PlayerSFouls {
    private Integer drawn;
    private Integer commited; // "commited" -> "committed" doğru yazım

    public Integer getDrawn() {
        return drawn;
    }

    public void setDrawn(Integer drawn) {
        this.drawn = drawn;
    }

    public Integer getCommitted() {
        return commited;
    }

    public void setCommitted(Integer committed) {
        this.commited = committed;
    }
}

class PlayerSCards {
    private Integer yellow;
    private Integer red;

    public Integer getYellow() {
        return yellow;
    }

    public void setYellow(Integer yellow) {
        this.yellow = yellow;
    }

    public Integer getRed() {
        return red;
    }

    public void setRed(Integer red) {
        this.red = red;
    }
}

class PlayerSPenalty {
    private Boolean won; // boolean -> Boolean
    private Integer commited;
    private Integer scored;
    private Integer missed;
    private Integer saved;

    public Boolean getWon() {
        return won;
    }

    public void setWon(Boolean won) {
        this.won = won;
    }

    public Integer getCommitted() {
        return commited;
    }

    public void setCommitted(Integer committed) {
        this.commited = committed;
    }

    public Integer getScored() {
        return scored;
    }

    public void setScored(Integer scored) {
        this.scored = scored;
    }

    public Integer getMissed() {
        return missed;
    }

    public void setMissed(Integer missed) {
        this.missed = missed;
    }

    public Integer getSaved() {
        return saved;
    }

    public void setSaved(Integer saved) {
        this.saved = saved;
    }
}