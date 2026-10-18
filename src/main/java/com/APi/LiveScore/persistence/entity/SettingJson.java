package com.APi.LiveScore.persistence.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "user_settings")
public class SettingJson {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id; // Veritabanı için birincil anahtar

	// Ana anahtar: kapalıysa hiçbir bildirim gönderilmez
	private boolean notificationsEnabled = true;

	// Tür bazlı tercihler (null = açık kabul edilir; eski kayıtlar için)
	private Boolean notifyGoals = true;
	private Boolean notifyMatchStatus = true;
	private Boolean notifyLineups = true;
	private Boolean notifyUpcoming = true;

	private String language;

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }

	public boolean isNotificationsEnabled() { return notificationsEnabled; }
	public void setNotificationsEnabled(boolean notificationsEnabled) { this.notificationsEnabled = notificationsEnabled; }

	public Boolean getNotifyGoals() { return notifyGoals; }
	public void setNotifyGoals(Boolean notifyGoals) { this.notifyGoals = notifyGoals; }

	public Boolean getNotifyMatchStatus() { return notifyMatchStatus; }
	public void setNotifyMatchStatus(Boolean notifyMatchStatus) { this.notifyMatchStatus = notifyMatchStatus; }

	public Boolean getNotifyLineups() { return notifyLineups; }
	public void setNotifyLineups(Boolean notifyLineups) { this.notifyLineups = notifyLineups; }

	public Boolean getNotifyUpcoming() { return notifyUpcoming; }
	public void setNotifyUpcoming(Boolean notifyUpcoming) { this.notifyUpcoming = notifyUpcoming; }

	public String getLanguage() { return language; }
	public void setLanguage(String language) { this.language = language; }
}
