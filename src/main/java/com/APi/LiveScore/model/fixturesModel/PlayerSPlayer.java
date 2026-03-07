package com.APi.LiveScore.model.fixturesModel;

public class PlayerSPlayer {
    private String id;
    private String name;
    private String photo; // "Photo" -> "photo" JSON ile uyumlu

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

    public String getPhoto() {
        return photo;
    }

    public void setPhoto(String photo) {
        this.photo = photo;
    }
}

