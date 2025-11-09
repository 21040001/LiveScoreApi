package com.APi.LiveScore.service.apiService;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

import com.APi.LiveScore.dto.api.ApiResponse;
import com.APi.LiveScore.model.fixturesModel.FixtureModelMain;

import reactor.core.publisher.Mono;

@Service
public class LiveScoreDataService {

	@Autowired
	private BaseApiService api;

	
	//Get Full Fixtures By Date
	public Mono<List<FixtureModelMain>> getFixtureByDate(String date, String timezone) {

		ParameterizedTypeReference<ApiResponse<List<FixtureModelMain>>> typeRef = new ParameterizedTypeReference<ApiResponse<List<FixtureModelMain>>>() {
		};

		return api.get(uriBuilder -> uriBuilder.path("/fixtures").queryParam("date", date)
				.queryParam("timezone", timezone).build(), typeRef).map(apiResponse -> {
					List<FixtureModelMain> list = apiResponse.getResponse();
					if (list == null || list.isEmpty()) {
						throw new RuntimeException("No fixtures found");
					}
					return list;
				});
	}
	
	//Get Full Fixtures By TeamId . Filter Season
	public Mono<List<FixtureModelMain>> getFixtureByTeamFilterOfSeason(String id, String timezone, int season) {

		ParameterizedTypeReference<ApiResponse<List<FixtureModelMain>>> typeRef = new ParameterizedTypeReference<ApiResponse<List<FixtureModelMain>>>() {
		};

		return api.get(uriBuilder -> uriBuilder.path("/fixtures").queryParam("team", id).queryParam("season", season)
				.queryParam("timezone", timezone).build(), typeRef).map(apiResponse -> {
					List<FixtureModelMain> list = apiResponse.getResponse();
					if (list == null || list.isEmpty()) {
						throw new RuntimeException("No fixtures found");
					}
					return list;
				});
	}
	
	//Get Full Fixtures By TeamId 
	public Mono<List<FixtureModelMain>> getFixtureByTeam(String id, String timezone, int season, String from,
			String to) {

		ParameterizedTypeReference<ApiResponse<List<FixtureModelMain>>> typeRef = new ParameterizedTypeReference<ApiResponse<List<FixtureModelMain>>>() {
		};

		return api.get(
				uriBuilder -> uriBuilder.path("/fixtures").queryParam("team", id).queryParam("season", season)
						.queryParam("from", from).queryParam("to", to).queryParam("timezone", timezone).build(),
				typeRef).map(apiResponse -> {
					List<FixtureModelMain> list = apiResponse.getResponse();
					if (list == null || list.isEmpty()) {
						throw new RuntimeException("No fixtures found");
					}
					return list;
				});
	}

	//Get Full Fixtures By LeagueId and Dates
	public Mono<List<FixtureModelMain>> getFixtureByLeague(int id, int season, String from, String to,
			String timezone) {

		ParameterizedTypeReference<ApiResponse<List<FixtureModelMain>>> typeRef = new ParameterizedTypeReference<ApiResponse<List<FixtureModelMain>>>() {
		};

		return api.get(
				uriBuilder -> uriBuilder.path("/fixtures").queryParam("league", id).queryParam("season", season)
						.queryParam("from", from).queryParam("to", to).queryParam("timezone", timezone).build(),
				typeRef).map(apiResponse -> {
					List<FixtureModelMain> list = apiResponse.getResponse();
					if (list == null || list.isEmpty()) {
						throw new RuntimeException("No fixtures found");
					}
					return list;
				});
	}

	//Get Full Fixtures By LeagueId . Filter Season
	public Mono<List<FixtureModelMain>> getFixtureByLeagueFilterOfSeason(int id, int season, String timezone) {

		ParameterizedTypeReference<ApiResponse<List<FixtureModelMain>>> typeRef = new ParameterizedTypeReference<ApiResponse<List<FixtureModelMain>>>() {
		};

		return api.get(uriBuilder -> uriBuilder.path("/fixtures").queryParam("league", id).queryParam("season", season)
				.queryParam("timezone", timezone).build(), typeRef).map(apiResponse -> {
					List<FixtureModelMain> list = apiResponse.getResponse();
					if (list == null || list.isEmpty()) {
						throw new RuntimeException("No fixtures found");
					}
					return list;
				});
	}
	public Mono<List<FixtureModelMain>> getFixtureByLeagueAndTeam(int teamId, int season, int leagueId, String timezone) {

		ParameterizedTypeReference<ApiResponse<List<FixtureModelMain>>> typeRef = new ParameterizedTypeReference<ApiResponse<List<FixtureModelMain>>>() {
		};

		return api.get(uriBuilder -> uriBuilder.path("/fixtures").queryParam("team", teamId).queryParam("league", leagueId).queryParam("season", season)
				.queryParam("timezone", timezone).build(), typeRef).map(apiResponse -> {
					List<FixtureModelMain> list = apiResponse.getResponse();
					if (list == null || list.isEmpty()) {
						throw new RuntimeException("No fixtures found");
					}
					return list;
				});
	}
	
	
	public Mono<List<FixtureModelMain>> getFixtureByPlayer(int id, int season, String timezone) {

		ParameterizedTypeReference<ApiResponse<List<FixtureModelMain>>> typeRef = new ParameterizedTypeReference<ApiResponse<List<FixtureModelMain>>>() {
		};

		return api.get(uriBuilder -> uriBuilder.path("/fixtures").queryParam("player", id).queryParam("season", season)
				.queryParam("timezone", timezone).build(), typeRef).map(apiResponse -> {
					List<FixtureModelMain> list = apiResponse.getResponse();
					if (list == null || list.isEmpty()) {
						throw new RuntimeException("No fixtures found");
					}
					return list;
				});
	}
	
	//Get  Fixture By Id
	public Mono<FixtureModelMain> getFixtureById(long id) {

		ParameterizedTypeReference<ApiResponse<List<FixtureModelMain>>> typeRef = new ParameterizedTypeReference<ApiResponse<List<FixtureModelMain>>>() {
		};

		return api.get(uriBuilder -> uriBuilder.path("/fixtures").queryParam("id", id).build(), typeRef)
				.map(apiResponse -> {
					List<FixtureModelMain> list = apiResponse.getResponse();
					if (list == null || list.isEmpty()) {
						throw new RuntimeException("Fixture not found: " + id);
					}
					return list.get(0);
				});
	}
	
	

}
