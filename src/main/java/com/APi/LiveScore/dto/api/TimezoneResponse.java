package com.APi.LiveScore.dto.api;

import com.fasterxml.jackson.annotation.JsonProperty;

public class TimezoneResponse {
    @JsonProperty("current")
    private int current;
    
    @JsonProperty("total")
    private int total;

    // Getter ve Setter'lar
    public int getCurrent() { return current; }
    public void setCurrent(int current) { this.current = current; }
    public int getTotal() { return total; }
    public void setTotal(int total) { this.total = total; }
}