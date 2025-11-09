package com.APi.LiveScore.dto.api;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.Map;

public class ApiResponse<T> {
    @JsonProperty("get")
    private String method;
    
    @JsonProperty("parameters")
    private Object parameters;
    
    @JsonProperty("errors")
    private List<String> errors;
    
    @JsonProperty("results")
    private int results;
    
    @JsonProperty("paging")
    private Paging paging; // ✅ TimezoneResponse yerine Paging kullan
    
    @JsonProperty("response")
    private T response;

    // GETTER ve SETTER'lar - Tüm alanlar için!
    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }
    
    public Object getParameters() { return parameters; }
    public void setParameters(Object parameters) { this.parameters = parameters; }
    
    public List<String> getErrors() { return errors; }
    public void setErrors(List<String> errors) { this.errors = errors; }
    
    public int getResults() { return results; }
    public void setResults(int results) { this.results = results; }
    
    public Paging getPaging() { return paging; }
    public void setPaging(Paging paging) { this.paging = paging; }
    
    // ✅ EN ÖNEMLİSİ: response getter/setter
    public T getResponse() { return response; }
    public void setResponse(T response) { this.response = response; }
}