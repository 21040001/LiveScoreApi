package com.APi.LiveScore.dto;

import java.util.List;


public class SectionFixtureListDto {
	private String title;
    private String country;
    private String flag;
    private List<FixturesListByDate> data;
    
    
    
	public SectionFixtureListDto(String title, String country, String flag, List<FixturesListByDate> data) {
		super();
		this.title = title;
		this.country = country;
		this.flag = flag;
		this.data = data;
	}
	public String getTitle() {
		return title;
	}
	public void setTitle(String title) {
		this.title = title;
	}
	public String getCountry() {
		return country;
	}
	public void setCountry(String country) {
		this.country = country;
	}
	public String getFlag() {
		return flag;
	}
	public void setFlag(String flag) {
		this.flag = flag;
	}
	public List<FixturesListByDate> getData() {
		return data;
	}
	public void setData(List<FixturesListByDate> data) {
		this.data = data;
	}
    
}
