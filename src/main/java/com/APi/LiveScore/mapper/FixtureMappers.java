package com.APi.LiveScore.mapper;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.APi.LiveScore.dto.FixtureH2HDto;
import com.APi.LiveScore.dto.FixtureStatsDto;
import com.APi.LiveScore.dto.FixturesListByDate;
import com.APi.LiveScore.dto.PlayerDto;
import com.APi.LiveScore.dto.PlayerStatisticDto;
import com.APi.LiveScore.dto.TeamSquadDto;
import com.APi.LiveScore.model.fixturesModel.FixtureModel;
import com.APi.LiveScore.model.fixturesModel.H2H;
import com.APi.LiveScore.model.fixturesModel.PlayerSPlayers;
import com.APi.LiveScore.model.fixturesModel.PlayerStatistics;
import com.APi.LiveScore.model.fixturesModel.PlayersStatistics;
import com.APi.LiveScore.model.fixturesModel.Static;
import com.APi.LiveScore.model.fixturesModel.TeamStatistics;
import com.APi.LiveScore.model.playerAndCoach.Player;
import com.APi.LiveScore.model.teamsModel.TeamSquad;

@Service
public class FixtureMappers {
	
	//@Autowired
	//private DataSyncService service;
	
	static TeamSquadDto mapperSquad(List<TeamSquad> squads) {
		TeamSquadDto squadDto = new TeamSquadDto();

		for (TeamSquad squad : squads) {
			List<PlayerDto> players = new ArrayList<>();
			for (Player player : squad.getPlayers()) {
				PlayerDto p = new PlayerDto();
				p.setId(player.getId());
				p.setAge(player.getAge());
				p.setName(player.getName());
				p.setNumber(player.getNumber());
				p.setPhoto(player.getPhoto());
				p.setPosition(player.getPosition());
				players.add(p);
			}
			squadDto.setLogo(squad.getTeam().getLogo());
			squadDto.setSquad(players);
			squadDto.setTeamId(squad.getTeam().getId());
			squadDto.setTeamName(squad.getTeam().getName());
		}
		return squadDto;
	}
	
	
	static public List<FixtureStatsDto> mapperStatisticsToFixtureStats(List<TeamStatistics> teamStatsList) {
		List<FixtureStatsDto> result = new ArrayList<>();

		if (teamStatsList == null || teamStatsList.size() < 2) {
			return result;
		}

		// İlk takımın istatistik tiplerini al (her iki takımda aynı)
		List<Static> homeStats = teamStatsList.get(0).getStatistics();
		List<Static> awayStats = teamStatsList.get(1).getStatistics();

		if (homeStats == null || awayStats == null) {
			return result;
		}

		// Her istatistik tipi için DTO oluştur
		for (int i = 0; i < homeStats.size(); i++) {
			Static homeStat = homeStats.get(i);
			Static awayStat = awayStats.get(i);

			FixtureStatsDto dto = new FixtureStatsDto();
			dto.setTitle(homeStat.getType());
			dto.setHomeValue(homeStat.getValue());
			dto.setAwayValue(awayStat.getValue());
			result.add(dto);
		}

		return result;
	}
	static List<String> mapperLastFixtureDto(List<FixtureModel> matches, String teamId) {
		List<String> results = new ArrayList<>();
		
		int limit = Math.min(matches.size(), 5);

		for (FixtureModel item : matches.subList(0, limit)) {
			String result = "D"; // default
			
			
			
			if (item.getTeams().getHome().getId().toString().equals(teamId)) {
				if (Boolean.TRUE.equals(item.getTeams().getHome().isWinner())) {
					result = "W";
				}
			} else if (item.getTeams().getAway().getId().toString().equals(teamId)) {
				if (Boolean.TRUE.equals(item.getTeams().getAway().isWinner())) {
					result = "W";
				} else if (Boolean.TRUE.equals(item.getTeams().getHome().isWinner())) {
					result = "L";
				}
			}

			results.add(result);
		}

		return results;
	}

	static public List<FixtureH2HDto> mapperH2HDto(List<H2H> matches) {
		List<FixtureH2HDto> h2h = new ArrayList<>();

		for (H2H item : matches) {
			FixtureH2HDto h = new FixtureH2HDto();
			h.setAwayClub(item.getTeams().getAway().getName());
			h.setAwayClubLogo(item.getTeams().getAway().getLogo());
			h.setAwayScore(item.getGoals().getAway());
			h.setDate(item.getFixture().getDate());
			h.setFixtureId(String.valueOf(item.getFixture().getId()));
			h.setHomeClub(item.getTeams().getHome().getName());
			h.setHomeClubLogo(item.getTeams().getHome().getLogo());
			h.setHomeScore(item.getGoals().getHome());
			h2h.add(h);
		}

		return h2h;
	}

	static public List<PlayerStatisticDto> mapperPlayerStatistics(List<PlayersStatistics> playersStats) {
		List<PlayerStatisticDto> playersStatistic = new ArrayList<>();

		if (playersStats == null || playersStats.isEmpty()) {
			return playersStatistic;
		}

		for (PlayersStatistics teamStats : playersStats) {
			if (teamStats.getPlayers() == null)
				continue;

			for (PlayerSPlayers playerData : teamStats.getPlayers()) {
				PlayerStatisticDto dto = new PlayerStatisticDto();

				// Oyuncu bilgileri
				if (playerData.getPlayer() != null) {
					dto.setId(String.valueOf(playerData.getPlayer().getId()));
					dto.setName(playerData.getPlayer().getName());
					dto.setImage(playerData.getPlayer().getPhoto());
				}

				// İstatistiklerden pozisyon ve rating
				if (playerData.getStatistics() != null && !playerData.getStatistics().isEmpty()) {
					PlayerStatistics stats = playerData.getStatistics().get(0);

					if (stats.getGames() != null) {
						dto.setPosition(stats.getGames().getPosition());

						// Rating'i string'den int'e çevir (örnek: "7.5" -> 75)
						String ratingStr = stats.getGames().getRating();
						if (ratingStr != null && !ratingStr.isEmpty()) {
							dto.setRating(ratingStr);
						} else {
							dto.setRating("");
						}
					}
				}

				playersStatistic.add(dto);
			}
		}

		return playersStatistic;
	}
	public List<FixturesListByDate> mapperFixtur(List<FixtureModel> fixtures) {
		List<FixturesListByDate> listFixture = new ArrayList<>();

		for (FixtureModel fixture : fixtures) {
			FixturesListByDate e = new FixturesListByDate();
			
			//arama cubuk veri besleme
			//service.syncTeam(Long.valueOf(fixture.getTeams().getHome().getId()), fixture.getTeams().getHome().getName(), fixture.getTeams().getHome().getLogo());
			//service.syncTeam(Long.valueOf(fixture.getTeams().getAway().getId()), fixture.getTeams().getAway().getName(), fixture.getTeams().getAway().getLogo());
			
			e.setId(fixture.getFixture().getId());
			e.setLeague(fixture.getLeague().getName());
			e.setAwayClub(fixture.getTeams().getAway().getName());
			e.setAwayScore(fixture.getGoals().getAway());
			e.setElapsed(fixture.getFixture().getStatus().getElapsed());
			e.setHomeClub(fixture.getTeams().getHome().getName());
			e.setCountry(fixture.getLeague().getCountry());
			e.setFlag(fixture.getLeague().getFlag());
			e.setHomeScore(fixture.getGoals().getHome());
			e.setStatu(fixture.getFixture().getStatus().getShortStatus());
			e.setHomeLogo(fixture.getTeams().getHome().getLogo());
			e.setHomeTeamId(fixture.getTeams().getHome().getId());
			e.setAwayLogo(fixture.getTeams().getAway().getLogo());
			e.setAwayTeamId(fixture.getTeams().getAway().getId());
			e.setRound(fixture.getLeague().getRound());
			e.setLeagueId(fixture.getLeague().getId());
			e.setDate(fixture.getFixture().getDate());
			listFixture.add(e);
		}
		return listFixture;
	}
}
