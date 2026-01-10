package com.APi.LiveScore.model.playerAndCoach;

import java.util.List;

public class PlayerStatistics {
	private Player player;
    private List<Statistic> statistics;

    
    public Player getPlayer() {
		return player;
	}
	public void setPlayer(Player player) {
		this.player = player;
	}
	public List<Statistic> getStatistics() { return statistics; }
    public void setStatistics(List<Statistic> statistics) { this.statistics = statistics; }
}

class Statistic {
    private Team team;
    private League league;
    private Games games;
    private Substitutes substitutes;
    private Shots shots;
    private Goals goals;
    private Passes passes;
    private Tackles tackles;
    private Duels duels;
    private Dribbles dribbles;
    private Fouls fouls;
    private Cards cards;
    private Penalty penalty;

    // Getter ve Setter'lar
    public Team getTeam() { return team; }
    public void setTeam(Team team) { this.team = team; }
    
    public League getLeague() { return league; }
    public void setLeague(League league) { this.league = league; }
    
    public Games getGames() { return games; }
    public void setGames(Games games) { this.games = games; }
    
    public Substitutes getSubstitutes() { return substitutes; }
    public void setSubstitutes(Substitutes substitutes) { this.substitutes = substitutes; }
    
    public Shots getShots() { return shots; }
    public void setShots(Shots shots) { this.shots = shots; }
    
    public Goals getGoals() { return goals; }
    public void setGoals(Goals goals) { this.goals = goals; }
    
    public Passes getPasses() { return passes; }
    public void setPasses(Passes passes) { this.passes = passes; }
    
    public Tackles getTackles() { return tackles; }
    public void setTackles(Tackles tackles) { this.tackles = tackles; }
    
    public Duels getDuels() { return duels; }
    public void setDuels(Duels duels) { this.duels = duels; }
    
    public Dribbles getDribbles() { return dribbles; }
    public void setDribbles(Dribbles dribbles) { this.dribbles = dribbles; }
    
    public Fouls getFouls() { return fouls; }
    public void setFouls(Fouls fouls) { this.fouls = fouls; }
    
    public Cards getCards() { return cards; }
    public void setCards(Cards cards) { this.cards = cards; }
    
    public Penalty getPenalty() { return penalty; }
    public void setPenalty(Penalty penalty) { this.penalty = penalty; }
}

class Team {
    private int id;
    private String name;
    private String logo;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getLogo() { return logo; }
    public void setLogo(String logo) { this.logo = logo; }
}

class League {
    private int id;
    private String name;
    private String country;
    private String logo;
    private String flag;
    private int season;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
    
    public String getLogo() { return logo; }
    public void setLogo(String logo) { this.logo = logo; }
    
    public String getFlag() { return flag; }
    public void setFlag(String flag) { this.flag = flag; }
    
    public int getSeason() { return season; }
    public void setSeason(int season) { this.season = season; }
}

class Games {
    private Integer appearences;
    private Integer lineups;
    private Integer minutes;
    private Object number; // null olabileceği için Object
    private String position;
    private String rating;
    private Boolean captain;

    public Integer getAppearences() { return appearences; }
    public void setAppearences(Integer appearences) { this.appearences = appearences; }
    
    public Integer getLineups() { return lineups; }
    public void setLineups(Integer lineups) { this.lineups = lineups; }
    
    public Integer getMinutes() { return minutes; }
    public void setMinutes(Integer minutes) { this.minutes = minutes; }
    
    public Object getNumber() { return number; }
    public void setNumber(Object number) { this.number = number; }
    
    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }
    
    public String getRating() { return rating; }
    public void setRating(String rating) { this.rating = rating; }
    
    public Boolean getCaptain() { return captain; }
    public void setCaptain(Boolean captain) { this.captain = captain; }
}

class Substitutes {
    private Integer in;
    private Integer out;
    private Integer bench;

    public Integer getIn() { return in; }
    public void setIn(Integer in) { this.in = in; }
    
    public Integer getOut() { return out; }
    public void setOut(Integer out) { this.out = out; }
    
    public Integer getBench() { return bench; }
    public void setBench(Integer bench) { this.bench = bench; }
}

class Shots {
    private Integer total;
    private Integer on;

    public Integer getTotal() { return total; }
    public void setTotal(Integer total) { this.total = total; }
    
    public Integer getOn() { return on; }
    public void setOn(Integer on) { this.on = on; }
}

class Goals {
    private Integer total;
    private Integer conceded;
    private Integer assists;
    private Object saves; // null olabileceği için Object

    public Integer getTotal() { return total; }
    public void setTotal(Integer total) { this.total = total; }
    
    public Integer getConceded() { return conceded; }
    public void setConceded(Integer conceded) { this.conceded = conceded; }
    
    public Integer getAssists() { return assists; }
    public void setAssists(Integer assists) { this.assists = assists; }
    
    public Object getSaves() { return saves; }
    public void setSaves(Object saves) { this.saves = saves; }
}

class Passes {
    private Integer total;
    private Integer key;
    private Integer accuracy;

    public Integer getTotal() { return total; }
    public void setTotal(Integer total) { this.total = total; }
    
    public Integer getKey() { return key; }
    public void setKey(Integer key) { this.key = key; }
    
    public Integer getAccuracy() { return accuracy; }
    public void setAccuracy(Integer accuracy) { this.accuracy = accuracy; }
}

class Tackles {
    private Integer total;
    private Integer blocks;
    private Integer interceptions;

    public Integer getTotal() { return total; }
    public void setTotal(Integer total) { this.total = total; }
    
    public Integer getBlocks() { return blocks; }
    public void setBlocks(Integer blocks) { this.blocks = blocks; }
    
    public Integer getInterceptions() { return interceptions; }
    public void setInterceptions(Integer interceptions) { this.interceptions = interceptions; }
}

class Duels {
    private Integer total;
    private Integer won;

    public Integer getTotal() { return total; }
    public void setTotal(Integer total) { this.total = total; }
    
    public Integer getWon() { return won; }
    public void setWon(Integer won) { this.won = won; }
}

class Dribbles {
    private Integer attempts;
    private Integer success;
    private Object past; // null olabileceği için Object

    public Integer getAttempts() { return attempts; }
    public void setAttempts(Integer attempts) { this.attempts = attempts; }
    
    public Integer getSuccess() { return success; }
    public void setSuccess(Integer success) { this.success = success; }
    
    public Object getPast() { return past; }
    public void setPast(Object past) { this.past = past; }
}

class Fouls {
    private Integer drawn;
    private Integer committed;

    public Integer getDrawn() { return drawn; }
    public void setDrawn(Integer drawn) { this.drawn = drawn; }
    
    public Integer getCommitted() { return committed; }
    public void setCommitted(Integer committed) { this.committed = committed; }
}

class Cards {
    private Integer yellow;
    private Integer yellowred;
    private Integer red;

    public Integer getYellow() { return yellow; }
    public void setYellow(Integer yellow) { this.yellow = yellow; }
    
    public Integer getYellowred() { return yellowred; }
    public void setYellowred(Integer yellowred) { this.yellowred = yellowred; }
    
    public Integer getRed() { return red; }
    public void setRed(Integer red) { this.red = red; }
}

class Penalty {
    private Object won; // null olabileceği için Object
    private Object commited; // null olabileceği için Object
    private Integer scored;
    private Integer missed;
    private Object saved; // null olabileceği için Object

    public Object getWon() { return won; }
    public void setWon(Object won) { this.won = won; }
    
    public Object getCommited() { return commited; }
    public void setCommited(Object commited) { this.commited = commited; }
    
    public Integer getScored() { return scored; }
    public void setScored(Integer scored) { this.scored = scored; }
    
    public Integer getMissed() { return missed; }
    public void setMissed(Integer missed) { this.missed = missed; }
    
    public Object getSaved() { return saved; }
    public void setSaved(Object saved) { this.saved = saved; }
}