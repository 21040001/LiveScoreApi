package com.APi.LiveScore.service.apiService;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.APi.LiveScore.dto.api.ApiResponse;
import com.APi.LiveScore.model.fixturesModel.Events;
import com.APi.LiveScore.model.fixturesModel.FixtureModel;
import com.APi.LiveScore.model.fixturesModel.H2H;
import com.APi.LiveScore.model.fixturesModel.Lineups;
import com.APi.LiveScore.model.fixturesModel.PlayersStatistics;
import com.APi.LiveScore.model.fixturesModel.TeamStatistics;
import com.APi.LiveScore.notification.FootballNotificationManager;

import reactor.core.publisher.Mono;

@Service
@EnableScheduling
public class FixtureDataService {

	@Autowired
	private BaseApiService api;

	private final FootballNotificationManager processor = new FootballNotificationManager();

	public Mono<List<FixtureModel>> getFixtureByDate(String date, String timezone) {

		ParameterizedTypeReference<ApiResponse<List<FixtureModel>>> typeRef = new ParameterizedTypeReference<ApiResponse<List<FixtureModel>>>() {
		};

		return api.get(uriBuilder -> uriBuilder.path("/fixtures").queryParam("date", date)
				.queryParam("timezone", timezone).build(), typeRef).map(apiResponse -> {
					List<FixtureModel> list = apiResponse.getResponse();
					if (list == null || list.isEmpty()) {
						throw new RuntimeException("No fixtures found");
					}
					System.out.println(list.size());
					return list;
				});
	}

	// Get Full Fixtures By TeamId . Filter Season
	public Mono<List<FixtureModel>> getFixtureByTeamFilterOfSeason(String id, String timezone, int season) {

		ParameterizedTypeReference<ApiResponse<List<FixtureModel>>> typeRef = new ParameterizedTypeReference<ApiResponse<List<FixtureModel>>>() {
		};

		return api.get(uriBuilder -> uriBuilder.path("/fixtures").queryParam("team", id).queryParam("season", season)
				.queryParam("timezone", timezone).build(), typeRef).map(apiResponse -> {
					List<FixtureModel> list = apiResponse.getResponse();
					if (list == null || list.isEmpty()) {
						throw new RuntimeException("No fixtures found");
					}
					return list;
				});
	}

	// Get Full Fixtures By TeamId
	public Mono<List<FixtureModel>> getFixtureByTeam(String id, String timezone, int season, String from, String to) {

		ParameterizedTypeReference<ApiResponse<List<FixtureModel>>> typeRef = new ParameterizedTypeReference<ApiResponse<List<FixtureModel>>>() {
		};

		return api.get(
				uriBuilder -> uriBuilder.path("/fixtures").queryParam("team", id).queryParam("season", season)
						.queryParam("from", from).queryParam("to", to).queryParam("timezone", timezone).build(),
				typeRef).map(apiResponse -> {
					List<FixtureModel> list = apiResponse.getResponse();
					if (list == null || list.isEmpty()) {
						throw new RuntimeException("No fixtures found");
					}
					return list;
				});
	}

	// Get Full Fixtures By LeagueId and Dates
	public Mono<List<FixtureModel>> getFixtureByLeague(int id, int season) {

		ParameterizedTypeReference<ApiResponse<List<FixtureModel>>> typeRef = new ParameterizedTypeReference<ApiResponse<List<FixtureModel>>>() {
		};

		return api.get(uriBuilder -> uriBuilder.path("/fixtures").queryParam("league", id).queryParam("season", season)
				.build(), typeRef).map(apiResponse -> {
					List<FixtureModel> list = apiResponse.getResponse();
					if (list == null || list.isEmpty()) {
						throw new RuntimeException("No fixtures found");
					}
					return list;
				});
	}

	public Mono<List<FixtureModel>> getNextFiveFixtureByLeague(int id, int season) {

		ParameterizedTypeReference<ApiResponse<List<FixtureModel>>> typeRef = new ParameterizedTypeReference<ApiResponse<List<FixtureModel>>>() {
		};

		return api.get(uriBuilder -> uriBuilder.path("/fixtures").queryParam("league", id).queryParam("season", season)
				.queryParam("next", 5).build(), typeRef).map(apiResponse -> {
					List<FixtureModel> list = apiResponse.getResponse();
					if (list == null || list.isEmpty()) {
						throw new RuntimeException("No fixtures found");
					}
					return list;
				});
	}

	// Get Full Fixtures By LeagueId . Filter Season
	public Mono<List<FixtureModel>> getFixtureByLeagueFilterOfSeason(int id, int season, String timezone) {

		ParameterizedTypeReference<ApiResponse<List<FixtureModel>>> typeRef = new ParameterizedTypeReference<ApiResponse<List<FixtureModel>>>() {
		};

		return api.get(uriBuilder -> uriBuilder.path("/fixtures").queryParam("league", id).queryParam("season", season)
				.queryParam("timezone", timezone).build(), typeRef).map(apiResponse -> {
					List<FixtureModel> list = apiResponse.getResponse();
					if (list == null || list.isEmpty()) {
						throw new RuntimeException("No fixtures found");
					}
					return list;
				});
	}

	public Mono<List<FixtureModel>> getFixtureByLeagueAndTeam(int teamId, int season, int leagueId, String timezone) {

		ParameterizedTypeReference<ApiResponse<List<FixtureModel>>> typeRef = new ParameterizedTypeReference<ApiResponse<List<FixtureModel>>>() {
		};

		return api.get(uriBuilder -> uriBuilder.path("/fixtures").queryParam("team", teamId)
				.queryParam("league", leagueId).queryParam("season", season).queryParam("timezone", timezone).build(),
				typeRef).map(apiResponse -> {
					List<FixtureModel> list = apiResponse.getResponse();
					if (list == null || list.isEmpty()) {
						throw new RuntimeException("No fixtures found");
					}
					return list;
				});
	}

	public Mono<List<FixtureModel>> getFixtureByPlayer(int id, int season, String timezone) {

		ParameterizedTypeReference<ApiResponse<List<FixtureModel>>> typeRef = new ParameterizedTypeReference<ApiResponse<List<FixtureModel>>>() {
		};

		return api.get(uriBuilder -> uriBuilder.path("/fixtures").queryParam("player", id).queryParam("season", season)
				.queryParam("timezone", timezone).build(), typeRef).map(apiResponse -> {
					List<FixtureModel> list = apiResponse.getResponse();
					if (list == null || list.isEmpty()) {
						throw new RuntimeException("No fixtures found");
					}
					return list;
				});
	}

	public Mono<FixtureModel> getFixtureById(String id, String timezone) {
		return api.get(uriBuilder -> uriBuilder.path("/fixtures").queryParam("id", id).queryParam("timezone", timezone)
				.build(), new ParameterizedTypeReference<ApiResponse<List<FixtureModel>>>() {
				}).map(apiResponse -> {
					List<FixtureModel> list = apiResponse.getResponse();
					if (list == null || list.isEmpty()) {
						throw new RuntimeException("No fixtures found for id: " + id);
					}
					// Listeden ilk (ve genellikle tek) fixture'ı döndür
					return list.get(0);
				});
	}

	public List<Events> getEventsByFixtureId(String fixtureId) {
		try {
			return api.get(uriBuilder -> uriBuilder.path("/fixtures/events").queryParam("fixture", fixtureId).build(),
					new ParameterizedTypeReference<ApiResponse<List<Events>>>() {
					}).map(ApiResponse::getResponse).blockOptional()
					.orElseThrow(() -> new RuntimeException("No events found for fixture id: " + fixtureId));
		} catch (Exception e) {
			System.err.println("Error fetching events: " + e.getMessage());
			return List.of(); // Hata durumunda boş liste
		}
	}

	public List<Lineups> getLineupsByFixtureId(String fixtureId) {
		try {
			return api.get(uriBuilder -> uriBuilder.path("/fixtures/lineups").queryParam("fixture", fixtureId).build(),
					new ParameterizedTypeReference<ApiResponse<List<Lineups>>>() {
					}).map(ApiResponse::getResponse).blockOptional()
					.orElseThrow(() -> new RuntimeException("No events found for fixture id: " + fixtureId));
		} catch (Exception e) {
			System.err.println("Error fetching events: " + e.getMessage());
			return List.of(); // Hata durumunda boş liste
		}
	}

	public List<TeamStatistics> getStatisticByFixture(String fixtureId) {

		try {
			return api
					.get(uriBuilder -> uriBuilder.path("/fixtures/statistics").queryParam("fixture", fixtureId).build(),
							new ParameterizedTypeReference<ApiResponse<List<TeamStatistics>>>() {
							})
					.map(ApiResponse::getResponse).blockOptional()
					.orElseThrow(() -> new RuntimeException("No events found for fixture id: " + fixtureId));
		} catch (Exception e) {
			System.err.println("Error fetching events: " + e.getMessage());
			return List.of(); // Hata durumunda boş liste
		}
	}

	public List<PlayersStatistics> getPlayerStatisticsByFixture(String fixtureId) {

		try {
			return api.get(uriBuilder -> uriBuilder.path("/fixtures/players").queryParam("fixture", fixtureId).build(),
					new ParameterizedTypeReference<ApiResponse<List<PlayersStatistics>>>() {
					}).map(ApiResponse::getResponse).blockOptional()
					.orElseThrow(() -> new RuntimeException("No statistics found for fixture id: " + fixtureId));
		} catch (Exception e) {
			System.err.println("Error fetching events: " + e.getMessage());
			return List.of(); // Hata durumunda boş liste
		}
	}

	public List<H2H> getH2HByTeamsId(String awayTeamId, String homeTeamId) {

		try {
			return api.get(
					uriBuilder -> uriBuilder.path("/fixtures/headtohead")
							.queryParam("h2h", awayTeamId + "-" + homeTeamId).build(),
					new ParameterizedTypeReference<ApiResponse<List<H2H>>>() {
					}).map(ApiResponse::getResponse).blockOptional()
					.orElseThrow(() -> new RuntimeException("No statistics found for fixture id: "));
		} catch (Exception e) {
			System.err.println("Error fetching events: " + e.getMessage());
			return List.of(); // Hata durumunda boş liste
		}
	}

	public List<FixtureModel> getLastFixturesByTeamId(String id, int season, String league, int lastCount) {

		try {
			return api.get(
					uriBuilder -> uriBuilder.path("/fixtures").queryParam("team", id).queryParam("season", season)
							.queryParam("league", league).build(),
					new ParameterizedTypeReference<ApiResponse<List<FixtureModel>>>() {
					}).map(ApiResponse::getResponse).blockOptional()
					.orElseThrow(() -> new RuntimeException("No statistics found for fixture id: "));
		} catch (Exception e) {
			System.err.println("Error fetching events: " + e.getMessage());
			return List.of(); // Hata durumunda boş liste
		}
	}

	public List<FixtureModel> getLastFiveFixturesByTeamId(String id, String timezone) {

		try {
			return api.get(
					uriBuilder -> uriBuilder.path("/fixtures").queryParam("team", id).queryParam("last", 5)
							.queryParam("timezone", timezone).build(),
					new ParameterizedTypeReference<ApiResponse<List<FixtureModel>>>() {
					}).map(ApiResponse::getResponse).blockOptional()
					.orElseThrow(() -> new RuntimeException("No statistics found for fixture id: "));
		} catch (Exception e) {
			System.err.println("Error fetching events: " + e.getMessage());
			return List.of(); // Hata durumunda boş liste
		}
	}

	public List<FixtureModel> getNextThreeFixturesByTeamId(String id, String timezone) {

		try {
			return api.get(
					uriBuilder -> uriBuilder.path("/fixtures").queryParam("team", id).queryParam("next", 5)
							.queryParam("timezone", timezone).build(),
					new ParameterizedTypeReference<ApiResponse<List<FixtureModel>>>() {
					}).map(ApiResponse::getResponse).blockOptional()
					.orElseThrow(() -> new RuntimeException("No statistics found for fixture id: "));
		} catch (Exception e) {
			System.err.println("Error fetching events: " + e.getMessage());
			return List.of(); // Hata durumunda boş liste
		}
	}

	// butun anli maclar alinir bu sekilde apide guncel veriler tulur

	@Scheduled(fixedRate = 30000)
	public void fetchJob() {
		ParameterizedTypeReference<ApiResponse<List<FixtureModel>>> typeRef = new ParameterizedTypeReference<>() {
		};

		api.get(uriBuilder -> uriBuilder.path("/fixtures").queryParam("live", "all").build(), typeRef)
				.map(ApiResponse::getResponse).subscribe(
						// VERİ GELDİĞİNDE DİĞER SINIFA PASLIYORUZ
						fixtures -> processor.processEvents(fixtures),
						error -> System.err.println("Bağlantı Hatası: " + error.getMessage()));
	}

}
