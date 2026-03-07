package com.APi.LiveScore.model.league;

import java.util.List;

public class StandingModel{
	private LeagueStanding league;

	public LeagueStanding getLeague() {
		return league;
	}

	public void setLeague(LeagueStanding league) {
		this.league = league;
	}
	
}

class LeagueStanding{
	private String id;
	private String name;
	private String country;
	private String logo;
	private String flag;
	private String season;
	private List<List<Standing>> standings;
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getCountry() {
		return country;
	}
	public void setCountry(String country) {
		this.country = country;
	}
	public String getLogo() {
		return logo;
	}
	public void setLogo(String logo) {
		this.logo = logo;
	}
	public String getFlag() {
		return flag;
	}
	public void setFlag(String flag) {
		this.flag = flag;
	}
	public String getSeason() {
		return season;
	}
	public void setSeason(String season) {
		this.season = season;
	}
	public List<List<Standing>> getStandings() {
		return standings;
	}
	public void setStandings(List<List<Standing>> standings) {
		this.standings = standings;
	}
	
	
}

class Standing {

    private int rank;
    private Team team;
    private int points;
    private int goalsDiff;
    private String group;
    private String form;
    private String status;
    private String description;
    private MatchStats all;
    private MatchStats home;
    private MatchStats away;
    private String update;

    public int getRank() {
        return rank;
    }

    public void setRank(int rank) {
        this.rank = rank;
    }

    public Team getTeam() {
        return team;
    }

    public void setTeam(Team team) {
        this.team = team;
    }

    public int getPoints() {
        return points;
    }

    public void setPoints(int points) {
        this.points = points;
    }

    public int getGoalsDiff() {
        return goalsDiff;
    }

    public void setGoalsDiff(int goalsDiff) {
        this.goalsDiff = goalsDiff;
    }

    public String getGroup() {
        return group;
    }

    public void setGroup(String group) {
        this.group = group;
    }

    public String getForm() {
        return form;
    }

    public void setForm(String form) {
        this.form = form;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public MatchStats getAll() {
        return all;
    }

    public void setAll(MatchStats all) {
        this.all = all;
    }

    public MatchStats getHome() {
        return home;
    }

    public void setHome(MatchStats home) {
        this.home = home;
    }

    public MatchStats getAway() {
        return away;
    }

    public void setAway(MatchStats away) {
        this.away = away;
    }

    public String getUpdate() {
        return update;
    }

    public void setUpdate(String update) {
        this.update = update;
    }

    public static class Team {
        private int id;
        private String name;
        private String logo;

        public int getId() {
            return id;
        }

        public void setId(int id) {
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
    }

    public static class MatchStats {
        private int played;
        private int win;
        private int draw;
        private int lose;
        private Goals goals;

        public int getPlayed() {
            return played;
        }

        public void setPlayed(int played) {
            this.played = played;
        }

        public int getWin() {
            return win;
        }

        public void setWin(int win) {
            this.win = win;
        }

        public int getDraw() {
            return draw;
        }

        public void setDraw(int draw) {
            this.draw = draw;
        }

        public int getLose() {
            return lose;
        }

        public void setLose(int lose) {
            this.lose = lose;
        }

        public Goals getGoals() {
            return goals;
        }

        public void setGoals(Goals goals) {
            this.goals = goals;
        }
    }

    public static class Goals {
        private int forGoals;
        private int against;

        // JSON'da "for" keyword olduğu için mapping gerekir
        @com.fasterxml.jackson.annotation.JsonProperty("for")
        public int getForGoals() {
            return forGoals;
        }

        @com.fasterxml.jackson.annotation.JsonProperty("for")
        public void setForGoals(int forGoals) {
            this.forGoals = forGoals;
        }

        public int getAgainst() {
            return against;
        }

        public void setAgainst(int against) {
            this.against = against;
        }
    }
}
