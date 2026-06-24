package com.APi.LiveScore.specialCup.model;



import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public class LeagueStandingsResponse {

    @JsonProperty("league")
    private League league;

    // Getters and Setters
    public League getLeague() {
        return league;
    }

    public void setLeague(League league) {
        this.league = league;
    }

    // ========== Inner Classes ==========

    public static class League {
        @JsonProperty("id")
        private Integer id;

        @JsonProperty("name")
        private String name;

        @JsonProperty("country")
        private String country;

        @JsonProperty("logo")
        private String logo;

        @JsonProperty("flag")
        private Object flag; // null olabilir, String veya Object

        @JsonProperty("season")
        private Integer season;

        @JsonProperty("standings")
        private List<List<Standing>> standings;

        // Getters and Setters
        public Integer getId() {
            return id;
        }

        public void setId(Integer id) {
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

        public Object getFlag() {
            return flag;
        }

        public void setFlag(Object flag) {
            this.flag = flag;
        }

        public Integer getSeason() {
            return season;
        }

        public void setSeason(Integer season) {
            this.season = season;
        }

        public List<List<Standing>> getStandings() {
            return standings;
        }

        public void setStandings(List<List<Standing>> standings) {
            this.standings = standings;
        }
    }

    public static class Standing {
        @JsonProperty("rank")
        private Integer rank;

        @JsonProperty("team")
        private Team team;

        @JsonProperty("points")
        private Integer points;

        @JsonProperty("goalsDiff")
        private Integer goalsDiff;

        @JsonProperty("group")
        private String group;

        @JsonProperty("form")
        private String form;

        @JsonProperty("status")
        private String status;

        @JsonProperty("description")
        private String description;

        @JsonProperty("all")
        private TeamStats all;

        @JsonProperty("home")
        private TeamStats home;

        @JsonProperty("away")
        private TeamStats away;

        @JsonProperty("update")
        private String update;

        // Getters and Setters
        public Integer getRank() {
            return rank;
        }

        public void setRank(Integer rank) {
            this.rank = rank;
        }

        public Team getTeam() {
            return team;
        }

        public void setTeam(Team team) {
            this.team = team;
        }

        public Integer getPoints() {
            return points;
        }

        public void setPoints(Integer points) {
            this.points = points;
        }

        public Integer getGoalsDiff() {
            return goalsDiff;
        }

        public void setGoalsDiff(Integer goalsDiff) {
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

        public TeamStats getAll() {
            return all;
        }

        public void setAll(TeamStats all) {
            this.all = all;
        }

        public TeamStats getHome() {
            return home;
        }

        public void setHome(TeamStats home) {
            this.home = home;
        }

        public TeamStats getAway() {
            return away;
        }

        public void setAway(TeamStats away) {
            this.away = away;
        }

        public String getUpdate() {
            return update;
        }

        public void setUpdate(String update) {
            this.update = update;
        }
    }

    public static class Team {
        @JsonProperty("id")
        private Integer id;

        @JsonProperty("name")
        private String name;

        @JsonProperty("logo")
        private String logo;

        // Getters and Setters
        public Integer getId() {
            return id;
        }

        public void setId(Integer id) {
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

    public static class TeamStats {
        @JsonProperty("played")
        private Integer played;

        @JsonProperty("win")
        private Integer win;

        @JsonProperty("draw")
        private Integer draw;

        @JsonProperty("lose")
        private Integer lose;

        @JsonProperty("goals")
        private Goals goals;

        // Getters and Setters
        public Integer getPlayed() {
            return played;
        }

        public void setPlayed(Integer played) {
            this.played = played;
        }

        public Integer getWin() {
            return win;
        }

        public void setWin(Integer win) {
            this.win = win;
        }

        public Integer getDraw() {
            return draw;
        }

        public void setDraw(Integer draw) {
            this.draw = draw;
        }

        public Integer getLose() {
            return lose;
        }

        public void setLose(Integer lose) {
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
        @JsonProperty("for")
        private Integer forGoals;

        @JsonProperty("against")
        private Integer against;

        // Getters and Setters
        public Integer getForGoals() {
            return forGoals;
        }

        public void setForGoals(Integer forGoals) {
            this.forGoals = forGoals;
        }

        public Integer getAgainst() {
            return against;
        }

        public void setAgainst(Integer against) {
            this.against = against;
        }
    }
}