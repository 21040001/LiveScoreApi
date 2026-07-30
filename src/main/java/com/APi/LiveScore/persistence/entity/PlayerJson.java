package com.APi.LiveScore.persistence.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class PlayerJson {
	@Id
	private Integer id; // API-Sports'tan gelen ID'yi kullanacağımız için Identity eklemiyoruz
	private String name;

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


	
}