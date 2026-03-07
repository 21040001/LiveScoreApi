package com.APi.LiveScore.service.apiService;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.crossstore.ChangeSetPersister.NotFoundException;
import org.springframework.stereotype.Service;

import com.APi.LiveScore.dto.api.ApiResponse;
import com.APi.LiveScore.model.fixturesModel.FixtureModel;
import com.APi.LiveScore.model.playerAndCoach.Coach;
import com.APi.LiveScore.model.playerAndCoach.Player;
import com.APi.LiveScore.model.playerAndCoach.PlayerStatistics;
import com.APi.LiveScore.model.playerAndCoach.PlayerTransfersApiResponse;
import com.APi.LiveScore.model.playerAndCoach.PlayerWrapper;

import reactor.core.publisher.Mono;

@Service
public class PlayerDataService {
	@Autowired
	private BaseApiService api;

	public Mono<Player> getPlayerById(String id) {

		ParameterizedTypeReference<ApiResponse<List<PlayerWrapper>>> typeRef = new ParameterizedTypeReference<ApiResponse<List<PlayerWrapper>>>() {
		};

		return api.get(uriBuilder -> uriBuilder.path("players/profiles").queryParam("player", id).build(), typeRef)
				.map(ApiResponse::getResponse).filter(list -> list != null && !list.isEmpty())
				.map(list -> list.get(0).getPlayer());
	}

	public Mono<List<Integer>> getPlayerSeasonsById(String id) {
		ParameterizedTypeReference<ApiResponse<List<Integer>>> typeRef = new ParameterizedTypeReference<ApiResponse<List<Integer>>>() {
		};
		return api.get(uriBuilder -> uriBuilder.path("players/seasons").queryParam("player", id).build(), typeRef).map(apiResponse -> {
			List<Integer> list = apiResponse.getResponse();
			if (list == null || list.isEmpty()) {
				throw new RuntimeException("No fixtures found");
			}
			System.out.println(list.size());
			return list;
		});
	}

	public Mono<List<PlayerStatistics>> getPlayerStatisticksById(String id, Integer season) {
		ParameterizedTypeReference<ApiResponse<List<PlayerStatistics>>> typeRef = new ParameterizedTypeReference<ApiResponse<List<PlayerStatistics>>>() {
		};

		 return api.get(uriBuilder -> uriBuilder.path("players").queryParam("id", id).queryParam("season", season).build(), typeRef)
				 .map(apiResponse -> {
						List<PlayerStatistics> list = apiResponse.getResponse();
						if (list == null || list.isEmpty()) {
							throw new RuntimeException("No statics found");
						}
						return list;
					});
	}
	
	public Mono<List<Coach>> getCoachByTeamId(String teamId) {
		ParameterizedTypeReference<ApiResponse<List<Coach>>> typeRef = new ParameterizedTypeReference<ApiResponse<List<Coach>>>() {
		};

		 return api.get(uriBuilder -> uriBuilder.path("coachs").queryParam("team", teamId).build(), typeRef)
				 .map(apiResponse -> {
						List<Coach> list = apiResponse.getResponse();
						if (list == null || list.isEmpty()) {
							throw new RuntimeException("No Coach inftormation found");
						}
						return list;
					});
	}
	
	
    // Method 4: Direkt JSON'daki yapıya göre
    public Mono<PlayerTransfersApiResponse.PlayerTransfers> getPlayerTransfers(String playerId) {
        ParameterizedTypeReference<ApiResponse<List<PlayerTransfersApiResponse.PlayerTransfers>>> typeRef = 
            new ParameterizedTypeReference<ApiResponse<List<PlayerTransfersApiResponse.PlayerTransfers>>>() {};
            
        return api.get(
            uriBuilder -> uriBuilder.path("transfers")
                .queryParam("player", playerId)
                .build(),
            typeRef
        )
        .flatMap(apiResponse -> {
            List<PlayerTransfersApiResponse.PlayerTransfers> transfers = apiResponse.getResponse();
            if (transfers == null || transfers.isEmpty()) {
				throw new RuntimeException("No transfers found");
			}
            return Mono.just(transfers.get(0));
        });
    }
    
    
	

}
