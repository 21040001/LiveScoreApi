package com.APi.LiveScore.service.apiService;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

import com.APi.LiveScore.dto.api.ApiResponse;
import com.APi.LiveScore.model.teamsModel.TeamSquad;
import com.APi.LiveScore.model.teamsModel.TeamStatistics;
import com.APi.LiveScore.model.teamsModel.Teams;

import reactor.core.publisher.Mono;

@Service
public class TeamsDataService {

	@Autowired
	private BaseApiService api;

	public Mono<List<Teams>> getTeamById(String id) {
		ParameterizedTypeReference<ApiResponse<List<Teams>>> typeRef = new ParameterizedTypeReference<ApiResponse<List<Teams>>>() {
		};
		try {

			return api.get(uriBuilder -> uriBuilder.path("/teams").queryParam("id", id).build(), typeRef)
					.map(apiResponse -> {
						List<Teams> list = apiResponse.getResponse();
						
						return list;
					});
		} catch (Exception e) {
			System.err.println("Error fetching events: " + e.getMessage());
			return Mono.empty(); // Hata durumunda boş liste
		}
	}
	
	public Mono<List<Teams>> getTeamByLeague(String leagueId, int season) {
		ParameterizedTypeReference<ApiResponse<List<Teams>>> typeRef = new ParameterizedTypeReference<ApiResponse<List<Teams>>>() {
		};
		try {

			return api.get(uriBuilder -> uriBuilder.path("/teams").queryParam("league", leagueId).queryParam("season", season).build(), typeRef)
					.map(apiResponse -> {
						List<Teams> list = apiResponse.getResponse();
						
						return list;
					});
		} catch (Exception e) {
			System.err.println("Error fetching events: " + e.getMessage());
			return Mono.empty(); // Hata durumunda boş liste
		}
	}
	
	public Mono<List<TeamSquad>> getSquadByTeamId(String id) {
		ParameterizedTypeReference<ApiResponse<List<TeamSquad>>> typeRef = new ParameterizedTypeReference<ApiResponse<List<TeamSquad>>>() {
		};

			return api.get(uriBuilder -> uriBuilder.path("/players/squads").queryParam("team", id).build(), typeRef)
					.map(apiResponse -> {
						List<TeamSquad> list = apiResponse.getResponse();
						
						return list;
					});		
		
	}
	
	public Mono<TeamStatistics> getTeamStatisticsByIdAndSeasonAndLeague(String teamId, int season, String leagueId) {
		ParameterizedTypeReference<ApiResponse<TeamStatistics>> typeRef = new ParameterizedTypeReference<ApiResponse<TeamStatistics>>() {
		};
		try {

			return api.get(uriBuilder -> uriBuilder.path("/teams/statistics").queryParam("league", leagueId).queryParam("team", teamId).queryParam("season", season).build(), typeRef)
					.map(apiResponse -> {
				TeamStatistics team = apiResponse.getResponse();
				
				return team;
			});
					
		} catch (Exception e) {
			System.err.println("Error fetching events: " + e.getMessage());
			return Mono.empty(); // Hata durumunda boş liste
		}
	}
	

}
