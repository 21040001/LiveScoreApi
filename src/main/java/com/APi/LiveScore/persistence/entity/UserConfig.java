package com.APi.LiveScore.persistence.entity;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class UserConfig {

    @Id
    @JsonProperty("deviceId")
    private String deviceId;

    @Column(unique = true) // Aynı cihazdan mükerrer kayıt olmasın
    private String deviceToken;

    // Bir kullanıcının bir favori listesi olur
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "favorites_id")
    private Favorites favorites;

    // Bir kullanıcının bir ayar dosyası olur
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "settings_id")
    private SettingJson settings;

    // Getter ve Setterlar (Aynen kalabilir veya Lombok @Data kullanabilirsin)
   
    public String getDeviceToken() { return deviceToken; }
    public String getDeviceId() {
		return deviceId;
	}
	public void setDeviceId(String deviceId) {
		this.deviceId = deviceId;
	}
	public void setDeviceToken(String deviceToken) { this.deviceToken = deviceToken; }
    public Favorites getFavorites() { return favorites; }
    public void setFavorites(Favorites favorites) { this.favorites = favorites; }
    public SettingJson getSettings() { return settings; }
    public void setSettings(SettingJson settings) { this.settings = settings; }
}