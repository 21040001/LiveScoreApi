package com.APi.LiveScore.model.fixturesModel;

import java.util.List;
import com.fasterxml.jackson.annotation.JsonProperty;

public class Lineups {
    
    @JsonProperty("team")
    private LineupTeam team;
    
    @JsonProperty("formation")
    private String formation;
    
    @JsonProperty("startXI")
    private List<StartXI> startXI;
    
    @JsonProperty("substitutes")
    private List<Substitute> substitutes;
    
    @JsonProperty("coach")
    private LineupCoach coach;

    // Getters and Setters
    public LineupTeam getTeam() {
        return team;
    }

    public void setTeam(LineupTeam team) {
        this.team = team;
    }

    public String getFormation() {
        return formation;
    }

    public void setFormation(String formation) {
        this.formation = formation;
    }

    public List<StartXI> getStartXI() {
        return startXI;
    }

    public void setStartXI(List<StartXI> startXI) {
        this.startXI = startXI;
    }

    public List<Substitute> getSubstitutes() {
        return substitutes;
    }

    public void setSubstitutes(List<Substitute> substitutes) {
        this.substitutes = substitutes;
    }

    public LineupCoach getCoach() {
        return coach;
    }

    public void setCoach(LineupCoach coach) {
        this.coach = coach;
    }
}