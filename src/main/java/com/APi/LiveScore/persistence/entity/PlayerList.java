package com.APi.LiveScore.persistence.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.*;

@Entity
@Table(name = "players")
public class PlayerList {

	    @Id
	    private Long id; // API-Football'dan gelen orijinal id

	    private String name;
	    private String position;
	    private String photoUrl;

	    // Oyuncu bir takıma ait olmalı (Many-to-One)
	    @ManyToOne(fetch = FetchType.LAZY)
	    @JoinColumn(name = "team_id") // MSSQL'de oluşacak kolon adı
	    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
	    private TeamList team;

		public Long getId() {
			return id;
		}

		public void setId(Long id) {
			this.id = id;
		}

		public String getName() {
			return name;
		}

		public void setName(String name) {
			this.name = name;
		}

		public String getPosition() {
			return position;
		}

		public void setPosition(String position) {
			this.position = position;
		}

		public String getPhotoUrl() {
			return photoUrl;
		}

		public void setPhotoUrl(String photoUrl) {
			this.photoUrl = photoUrl;
		}

		public TeamList getTeam() {
			return team;
		}

		public void setTeam(TeamList team) {
			this.team = team;
		}

	    // Getter ve Setter metotları...
	    
}