package com.APi.LiveScore.model;

import java.util.List;

public class Coach {

	private int id;
	private String name;
	private String firstName;
	private String lastName;
	private short age;
	private birth birth;
	private String nationality;
	private int height;
	private int weight;
	private String photo;
	private teams team;
	private List<career> career;

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getFirstName() {
		return firstName;
	}

	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}

	public String getLastName() {
		return lastName;
	}

	public void setLastName(String lastName) {
		this.lastName = lastName;
	}

	public short getAge() {
		return age;
	}

	public void setAge(short age) {
		this.age = age;
	}

	public birth getBirth() {
		return birth;
	}

	public void setBirth(birth birth) {
		this.birth = birth;
	}

	public String getNationality() {
		return nationality;
	}

	public void setNationality(String nationality) {
		this.nationality = nationality;
	}

	public int getHeight() {
		return height;
	}

	public void setHeight(int height) {
		this.height = height;
	}

	public int getWeight() {
		return weight;
	}

	public void setWeight(int weight) {
		this.weight = weight;
	}

	public String getPhoto() {
		return photo;
	}

	public void setPhoto(String photo) {
		this.photo = photo;
	}

	public teams getTeam() {
		return team;
	}

	public void setTeam(teams team) {
		this.team = team;
	}

	public List<career> getCareer() {
		return career;
	}

	public void setCareer(List<career> career) {
		this.career = career;
	}

}

class birth {
	private String date;
	private String place;
	private String country;

	public String getDate() {
		return date;
	}

	public void setDate(String date) {
		this.date = date;
	}

	public String getPlace() {
		return place;
	}

	public void setPlace(String place) {
		this.place = place;
	}

	public String getCountry() {
		return country;
	}

	public void setCountry(String country) {
		this.country = country;
	}

}

class teams {
	private int id;
	private String name;
	private String logo;

	public int getId() {
		return id;
	}

	public void setId(int id) {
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

class career {
	private teams team;
	private String start;
	private String end;

	public teams getTeam() {
		return team;
	}

	public void setTeam(teams team) {
		this.team = team;
	}

	public String getStart() {
		return start;
	}

	public void setStart(String start) {
		this.start = start;
	}

	public String getEnd() {
		return end;
	}

	public void setEnd(String end) {
		this.end = end;
	}

}