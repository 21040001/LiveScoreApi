package com.APi.LiveScore.service.apiService;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.crossstore.ChangeSetPersister.NotFoundException;
import org.springframework.stereotype.Service;

import com.APi.LiveScore.dto.api.ApiResponse;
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

	public List<Integer> getPlayerSeasonsById() {

		return null;
	}

	public Mono<List<PlayerStatistics>> getPlayerStatisticksById(String id, Integer season) {
		ParameterizedTypeReference<ApiResponse<List<PlayerStatistics>>> typeRef = new ParameterizedTypeReference<ApiResponse<List<PlayerStatistics>>>() {
		};

		 return api.get(uriBuilder -> uriBuilder.path("players").queryParam("id", "276").queryParam("season", "2022").build(), typeRef)
				 .map(apiResponse -> {
						List<PlayerStatistics> list = apiResponse.getResponse();
						if (list == null || list.isEmpty()) {
							throw new RuntimeException("No statics found");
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
