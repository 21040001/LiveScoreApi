package com.APi.LiveScore.model;

import org.springframework.stereotype.Component;

@Component
public class Country {
    private String name;
    private String code;
    private String flag;
    
    // No-args constructor (Spring için gerekli)
    public Country() {}
    
    // Constructor
    public Country(String name, String code, String flag) {
        this.name = name;
        this.code = code;
        this.flag = flag;
    }
    
    // Getters and Setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    
    public String getFlag() { return flag; }
    public void setFlag(String flag) { this.flag = flag; }
    
    @Override
    public String toString() {
        return "Country{name='" + name + "', code='" + code + "', flag='" + flag + "'}";
    }
}