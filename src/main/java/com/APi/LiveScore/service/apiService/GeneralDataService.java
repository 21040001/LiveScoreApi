package com.APi.LiveScore.service.apiService;

import com.APi.LiveScore.dto.api.ApiResponse;
import com.APi.LiveScore.model.Country;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import java.util.List;

@Service
public class GeneralDataService {

    @Autowired
    private WebClient footballWebClient; // Doğrudan WebClient enjekte edin

    @Autowired
    private BaseApiService api;
    
    public Mono<List<String>> getTimezones() {
        ParameterizedTypeReference<ApiResponse<List<String>>> typeRef = 
            new ParameterizedTypeReference<ApiResponse<List<String>>>() {};
        
        return footballWebClient.get()
                .uri("/timezone")
                .retrieve()
                .bodyToMono(typeRef)
                .map(apiResponse -> apiResponse.getResponse())
                .doOnSuccess(timezones -> {
                    System.out.println("✅ " + timezones.size() + " timezone alındı");
                    timezones.stream().limit(5).forEach(tz -> System.out.println("  - " + tz));
                })
                .doOnError(error -> {
                    System.err.println("❌ Timezone hatası: " + error.getMessage());
                    error.printStackTrace();
                });
    }
    
    public Mono<List<Country>> getCountries(){
    	ParameterizedTypeReference<ApiResponse<List<Country>>> typeRef = 
                new ParameterizedTypeReference<ApiResponse<List<Country>>>() {};
                
                return footballWebClient.get()
                        .uri("/countries")
                        .retrieve()
                        .bodyToMono(typeRef)
                        .map(apiResponse -> apiResponse.getResponse())
                        .doOnSuccess(timezones -> {
                            System.out.println("✅ " + timezones.size() + " davlatlar olindi");
                            timezones.stream().limit(5).forEach(tz -> System.out.println("  - " + tz));
                        })
                        .doOnError(error -> {
                            System.err.println("❌ Country errors: " + error.getMessage());
                            error.printStackTrace();
                        });
    }
    
    public Mono<Country> getCountry(String code){
        // ✅ Doğru TypeReference: ApiResponse içinde List<Country>
        ParameterizedTypeReference<ApiResponse<List<Country>>> typeRef = 
                new ParameterizedTypeReference<ApiResponse<List<Country>>>() {};
                
        return api.get(uriBuilder -> uriBuilder
                .path("/countries")  // ✅ Doğru path
                .queryParam("code", code)
                .build(), typeRef)
                .map(apiResponse -> {
                    // ✅ Response'dan ilk country'yi al
                    List<Country> countries = apiResponse.getResponse();
                    if (countries != null && !countries.isEmpty()) {
                        return countries.get(0);
                    }
                    throw new RuntimeException("Country not found for code: " + code);
                });
    }
    
}