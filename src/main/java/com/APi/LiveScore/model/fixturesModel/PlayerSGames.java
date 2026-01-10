package com.APi.LiveScore.model.fixturesModel;

public class PlayerSGames {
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