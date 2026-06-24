package com.APi.LiveScore.specialCup.apiService;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

import com.APi.LiveScore.dto.api.ApiResponse;
import com.APi.LiveScore.model.fixturesModel.FixtureModel;
import com.APi.LiveScore.service.apiService.BaseApiService;
import com.APi.LiveScore.specialCup.model.LeagueStandingsResponse;

import reactor.core.publisher.Mono;

@Service
public class SpecialCupApiService {
	
	@Autowired
	private BaseApiService api;

	public Mono<LeagueStandingsResponse> getStandingSpecialCup(String id, String season) {
		
		return api.get(uriBuilder -> uriBuilder.path("/standings").queryParam("league", id).queryParam("season", season)
				.build(), new ParameterizedTypeReference<ApiResponse<List<LeagueStandingsResponse>>>() {
				}).map(apiResponse -> {
					List<LeagueStandingsResponse> list = apiResponse.getResponse();
					if (list == null || list.isEmpty()) {
						throw new RuntimeException("No Season found for id: " + id);
					}
					// Listeden ilk (ve genellikle tek) fixture'ı döndür
					return list.get(0);
				});
	}
	
	public Mono<List<FixtureModel>> getFinishedFixtureByLeague(String league, String season, String status) {

		ParameterizedTypeReference<ApiResponse<List<FixtureModel>>> typeRef = new ParameterizedTypeReference<ApiResponse<List<FixtureModel>>>() {
		};

		return api.get(uriBuilder -> uriBuilder.path("/fixtures").queryParam("league", league)
				.queryParam("season", season).queryParam("status", status).build(), typeRef).map(apiResponse -> {
					List<FixtureModel> list = apiResponse.getResponse();
					if (list == null || list.isEmpty()) {
						throw new RuntimeException("No fixtures found");
					}
					System.out.println(list.size());
					return list;
				});
	}
	
}
