package com.APi.LiveScore.model;

import java.util.List;

import com.APi.LiveScore.dto.PlayerDto;

public class TeamDto {
    private String teamId;
    private String teamName;
    private String shortName;
    private String country;
    private String stadium;
    private int founded;
    private String coach;
    private String capacity;
    private String logo;
    private List<PlayerDto> squad;
    // Stadyum ve kulüp ek bilgileri (API-Football /teams → venue)
    private String city;
    private String venueImage;
    private String surface;
    private boolean national;

    // Constructors
    public TeamDto() {}

    public TeamDto(String teamId, String teamName, String shortName, String country, 
                String stadium, int founded, String coach, String capacity, 
                String logo, List<PlayerDto> squad) {
        this.teamId = teamId;
        this.teamName = teamName;
        this.shortName = shortName;
        this.country = country;
        this.stadium = stadium;
        this.founded = founded;
        this.coach = coach;
        this.capacity = capacity;
        this.logo = logo;
        this.squad = squad;
    }

    // Getters and Setters
    public String getTeamId() {
        return teamId;
    }

    public void setTeamId(String teamId) {
        this.teamId = teamId;
    }
    


	public String getTeamName() {
        return teamName;
    }

    public void setTeamName(String teamName) {
        this.teamName = teamName;
    }

    public String getShortName() {
        return shortName;
    }

    public void setShortName(String shortName) {
        this.shortName = shortName;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getStadium() {
        return stadium;
    }

    public void setStadium(String stadium) {
        this.stadium = stadium;
    }

    public int getFounded() {
        return founded;
    }

    public void setFounded(int founded) {
        this.founded = founded;
    }

    public String getCoach() {
        return coach;
    }

    public void setCoach(String coach) {
        this.coach = coach;
    }

    public String getCapacity() {
        return capacity;
    }

    public void setCapacity(String capacity) {
        this.capacity = capacity;
    }

    public String getLogo() {
        return logo;
    }

    public void setLogo(String logo) {
        this.logo = logo;
    }

    public List<PlayerDto> getSquad() {
        return squad;
    }

    public void setSquad(List<PlayerDto> squad) {
        this.squad = squad;
    }

    @Override
    public String toString() {
        return "Team{" +
                "teamId=" + teamId +
                ", teamName='" + teamName + '\'' +
                ", shortName='" + shortName + '\'' +
                ", country='" + country + '\'' +
                ", stadium='" + stadium + '\'' +
                ", founded='" + founded + '\'' +
                ", coach='" + coach + '\'' +
                ", capacity='" + capacity + '\'' +
                ", logo='" + logo + '\'' +
                ", squadSize=" + (squad != null ? squad.size() : 0) +
                '}';
    }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getVenueImage() { return venueImage; }
    public void setVenueImage(String venueImage) { this.venueImage = venueImage; }
    public String getSurface() { return surface; }
    public void setSurface(String surface) { this.surface = surface; }
    public boolean isNational() { return national; }
    public void setNational(boolean national) { this.national = national; }
}
