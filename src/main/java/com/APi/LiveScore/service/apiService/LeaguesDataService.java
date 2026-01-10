package com.APi.LiveScore.service.apiService;

import java.util.Collections;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;

import com.APi.LiveScore.dto.api.ApiResponse;
import com.APi.LiveScore.model.league.Leagues;

import reactor.core.publisher.Mono;

public class LeaguesDataService {
	@Autowired
    private BaseApiService api;
	
	public Mono<List<Leagues>> getAllLeagues(String code){
	    ParameterizedTypeReference<ApiResponse<List<Leagues>>> typeRef = 
	            new ParameterizedTypeReference<ApiResponse<List<Leagues>>>() {};
	            
	    return api.get(uriBuilder -> uriBuilder
	            .path("/leagues")
	            .queryParam("code", code)  // ✅ code parametresini ekle
	            .build(), typeRef)
	            .map(ApiResponse::getResponse)  // ✅ Tüm listeyi dön
	            .switchIfEmpty(Mono.just(Collections.emptyList()));  // ✅ Boşsa empty list dön
	}
	
	
    
}
