package com.APi.LiveScore.model.fixturesModel;

import com.fasterxml.jackson.annotation.JsonProperty;

public class LineupTeam {
    
    @JsonProperty("id")
    private Integer id;
    
    @JsonProperty("name")
    private String name;
    
    @JsonProperty("logo")
    private String logo;
    
    @JsonProperty("colors")
    private LineupColors colors;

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

    public LineupColors getColors() {
        return colors;
    }

    public void setColors(LineupColors colors) {
        this.colors = colors;
    }
}