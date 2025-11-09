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

class PlayerSPlayers {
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

class PlayerSPlayer {
    private long id;
    private String name;
    private String photo; // "Photo" -> "photo" JSON ile uyumlu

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

    public String getPhoto() {
        return photo;
    }

    public void setPhoto(String photo) {
        this.photo = photo;
    }
}

class PlayerStatistics {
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

class PlayerSGames {
    private Integer minutes; // short -> Integer (nullable için)
    private Integer number;  // short -> Integer (nullable için)
    private String position;
    private String rating;
    private Boolean captain; // boolean -> Boolean (nullable için)
    private Boolean substitute; // boolean -> Boolean (nullable için)

    public Integer getMinutes() {
        return minutes;
    }

    public void setMinutes(Integer minutes) {
        this.minutes = minutes;
    }

    public Integer getNumber() {
        return number;
    }

    public void setNumber(Integer number) {
        this.number = number;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public String getRating() {
        return rating;
    }

    public void setRating(String rating) {
        this.rating = rating;
    }

    public Boolean getCaptain() {
        return captain;
    }

    public void setCaptain(Boolean captain) {
        this.captain = captain;
    }

    public Boolean getSubstitute() {
        return substitute;
    }

    public void setSubstitute(Boolean substitute) {
        this.substitute = substitute;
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