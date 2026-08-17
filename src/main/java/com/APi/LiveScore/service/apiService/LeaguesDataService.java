package com.APi.LiveScore.service.apiService;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

import com.APi.LiveScore.dto.api.ApiResponse;
import com.APi.LiveScore.model.league.StandingModel;
import com.APi.LiveScore.model.league.Leagues;
import com.APi.LiveScore.model.playerAndCoach.PlayerStatistics;

import reactor.core.publisher.Mono;

@Service
public class LeaguesDataService {

    @Autowired
    private BaseApiService api;

    public Mono<Leagues> getLeague(String id) {

        ParameterizedTypeReference<ApiResponse<List<Leagues>>> typeRef =
                new ParameterizedTypeReference<>() {};

        return api.get(
                uriBuilder -> uriBuilder
                        .path("/leagues")   // ✅ DOĞRU ENDPOINT
                        .queryParam("id", id)
                        .build(),
                typeRef
        ).map(apiResponse -> {

            List<Leagues> list = apiResponse.getResponse();

            if (list == null || list.isEmpty()) {
                throw new RuntimeException("League not found for id=" + id);
            }

            return list.get(0);
        });
    }
    
    public Mono<List<PlayerStatistics>> getTopScorerByLeague(String league, String season) {

		ParameterizedTypeReference<ApiResponse<List<PlayerStatistics>>> typeRef = new ParameterizedTypeReference<ApiResponse<List<PlayerStatistics>>>() {
		};

		return api.get(uriBuilder -> uriBuilder.path("/players/topscorers").queryParam("league", league).queryParam("season", season)
				.build(), typeRef).map(apiResponse -> {
					List<PlayerStatistics> list = apiResponse.getResponse();
					if (list == null || list.isEmpty()) {
						throw new RuntimeException("No top scorers found");
					}
					System.out.println(list.size());
					return list;
				});
	}

    public Mono<List<StandingModel>> getStandingByLeague(String league, String season) {

		ParameterizedTypeReference<ApiResponse<List<StandingModel>>> typeRef = new ParameterizedTypeReference<ApiResponse<List<StandingModel>>>() {
		};

		return api.get(uriBuilder -> uriBuilder.path("standings").queryParam("league", league).queryParam("season", season)
				.build(), typeRef).map(apiResponse -> {
					List<StandingModel> list = apiResponse.getResponse();
					if (list == null || list.isEmpty()) {
						throw new RuntimeException("No stading found");
					}
					System.out.println(list.size());
					return list;
				});
	}
    
    public Mono<List<Leagues>> getLeaguesByTeam(int teamId){
    	ParameterizedTypeReference<ApiResponse<List<Leagues>>> typeRef = new ParameterizedTypeReference<ApiResponse<List<Leagues>>>() {
		};

		return api.get(uriBuilder -> uriBuilder.path("/leagues").queryParam("team", teamId)
				.build(), typeRef).map(apiResponse -> {
					List<Leagues> list = apiResponse.getResponse();
					if (list == null || list.isEmpty()) {
						throw new RuntimeException("No leagues found");
					}
					System.out.println(list.size());
					return list;
				});
    }
    
    public Mono<List<Leagues>> getAllLeagues(){
    	ParameterizedTypeReference<ApiResponse<List<Leagues>>> typeRef = new ParameterizedTypeReference<ApiResponse<List<Leagues>>>() {
		};

		return api.get(uriBuilder -> uriBuilder.path("/leagues")
				.build(), typeRef).map(apiResponse -> {
					List<Leagues> list = apiResponse.getResponse();
					if (list == null || list.isEmpty()) {
						throw new RuntimeException("No leagues found");
					}
					System.out.println(list.size());
					return list;
				});
    }
}
