package com.APi.LiveScore.service.controllerService;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;

import com.APi.LiveScore.dto.EventsDto;
import com.APi.LiveScore.dto.FixtureH2HDto;
import com.APi.LiveScore.dto.FixtureInfoDto;
import com.APi.LiveScore.dto.FixtureStatsDto;
import com.APi.LiveScore.dto.FixturesListByDate;
import com.APi.LiveScore.dto.MatchDetail;
import com.APi.LiveScore.dto.PlayerDto;
import com.APi.LiveScore.dto.PlayerStatisticDto;
import com.APi.LiveScore.dto.TeamSquadDto;
import com.APi.LiveScore.service.apiService.FixtureDataService;
import com.APi.LiveScore.model.fixturesModel.Events;
import com.APi.LiveScore.model.fixturesModel.FixtureModel;
import com.APi.LiveScore.model.fixturesModel.H2H;
import com.APi.LiveScore.model.fixturesModel.LineupCoach;
import com.APi.LiveScore.model.fixturesModel.Lineups;
import com.APi.LiveScore.model.fixturesModel.PlayerSPlayers;
import com.APi.LiveScore.model.fixturesModel.PlayerStatistics;
import com.APi.LiveScore.model.fixturesModel.PlayersStatistics;
import com.APi.LiveScore.model.fixturesModel.Static;
import com.APi.LiveScore.model.fixturesModel.TeamStatistics;
import com.APi.LiveScore.model.playerAndCoach.Player;
import com.APi.LiveScore.model.teamsModel.TeamSquad;
import com.APi.LiveScore.model.teamsModel.Teams;

@Component
public class FixtureService {

	@Autowired
	private FixtureDataService api;

	@Autowired
	private TeamsService teams;
	
	@Cacheable(value = "matchesCache", key = "#date + '|' + #timezone")
	public List<FixturesListByDate> getFixturesByDate(String date, String timezone) {
		System.out.println("🔴🔴🔴 CACHE MISS - API'ye istek atılıyor: " + date + " | " + timezone);

		List<FixtureModel> fixtures = api.getFixtureByDate(date, timezone).block();
		List<FixturesListByDate> result = mapperFixtur(fixtures);

		System.out.println("✅ Veri alındı, cache'e kaydedilecek: " + result.size() + " maç");
		return result;
	}

	@Cacheable(value = "matchesCacheByTeamSeason", key = "#id + '|' + #timezone + '|' + #season")
	public List<FixturesListByDate> getFixtureByTeamFilterOfSeason(String id, String timezone, int season) {
		List<FixtureModel> fixtures = api.getFixtureByTeamFilterOfSeason(id, timezone, season).block();

		return mapperFixtur(fixtures);
	}

	@Cacheable(value = "matchesCacheByTeam", key = "#id + '|' + #timezone + '|' + #season + '|' + #from + '|' + #to")
	public List<FixturesListByDate> getFixtureByTeam(String id, String timezone, int season, String from, String to) {
		List<FixtureModel> fixtures = api.getFixtureByTeam(id, timezone, season, from, to).block();

		return mapperFixtur(fixtures);
	}

	@Cacheable(value = "matchesCacheByLeague", key = "#id + '|' + #timezone + '|' + #season + '|' + #from + '|' + #to")
	public List<FixturesListByDate> getFixtureByLeague(int id, int season, String from, String to, String timezone) {
		List<FixtureModel> fixtures = api.getFixtureByLeague(id, season, from, to, timezone).block();

		return mapperFixtur(fixtures);
	}

	@Cacheable(value = "matchesCacheByLeagueSeason", key = "#id + '|' + #timezone + '|' + #season")
	public List<FixturesListByDate> getFixtureByLeagueFilterOfSeason(int id, int season, String timezone) {
		List<FixtureModel> fixtures = api.getFixtureByLeagueFilterOfSeason(id, season, timezone).block();

		return mapperFixtur(fixtures);
	}

	@Cacheable(value = "matchesCacheByLeagueAndTeam", key = "#teamId + '|' + #timezone + '|' + #leagueId")
	public List<FixturesListByDate> getFixtureByLeagueAndTeam(int teamId, int season, int leagueId, String timezone) {
		List<FixtureModel> fixtures = api.getFixtureByLeagueAndTeam(teamId, season, leagueId, timezone).block();

		return mapperFixtur(fixtures);
	}

	@Cacheable(value = "matchesCacheByPlayer", key = "#id + '|' + #timezone + '|' + #season")
	public List<FixturesListByDate> getFixtureByPlayer(int id, int season, String timezone) {
		List<FixtureModel> fixtures = api.getFixtureByPlayer(id, season, timezone).block();

		return mapperFixtur(fixtures);
	}

	@Cacheable(value = "matchesCacheById", key = "#id + '|' + #timezone")
	public MatchDetail getFixtureDetailById(String id, String timezone) {

		FixtureModel fixtures;
		try {
		    fixtures = api.getFixtureById(id, timezone).block();
		    if (fixtures == null) {
		        throw new RuntimeException("fixtures NULL");
		    }
		    System.out.println("✔ fixtures OK");
		} catch (Exception e) {
		    throw new RuntimeException("❌ getFixtureById failed", e);
		}

		List<Lineups> lineup;
		try {
		    lineup = api.getLineupsByFixtureId(id);
		    System.out.println("✔ lineup OK, size=" + (lineup != null ? lineup.size() : "null"));
		} catch (Exception e) {
		    throw new RuntimeException("❌ getLineupsByFixtureId failed", e);
		}

		List<TeamSquad> awaySquad = null;
		try {
		    Integer awayId = fixtures.getTeams().getAway().getId();
		    if (awayId == null) throw new RuntimeException("away team id NULL");
		    if(teams.getTeamSquad(awayId.toString()) == null) {System.out.println("kadro Mevcut degil");}else{awaySquad = teams.getTeamSquad(awayId.toString());};
		    System.out.println("✔ awaySquad OK");
		} catch (Exception e) {
		    throw new RuntimeException("❌ awaySquad failed" , e);
		}

		List<TeamSquad> homeSquad = null;
		try {
		    Integer homeId = fixtures.getTeams().getHome().getId();
		    if (homeId == null) throw new RuntimeException("home team id NULL");
		    if(teams.getTeamSquad(homeId.toString()) == null) {System.out.println("Kadro Mevcut degil");}else{homeSquad = teams.getTeamSquad(homeId.toString());};
			   
		    
		    System.out.println("✔ homeSquad OK");
		} catch (Exception e) {
		    throw new RuntimeException("❌ homeSquad failed", e);
		}

		List<TeamStatistics> statics;
		try {
		    statics = api.getStatisticByFixture(id);
		    System.out.println("✔ statics OK");
		} catch (Exception e) {
		    throw new RuntimeException("❌ getStatisticByFixture failed", e);
		}

		List<PlayersStatistics> playerStatistics;
		try {
		    playerStatistics = api.getPlayerStatisticsByFixture(id);
		    System.out.println("✔ playerStatistics OK");
		} catch (Exception e) {
		    throw new RuntimeException("❌ getPlayerStatisticsByFixture failed", e);
		}

		List<H2H> h2h;
		try {
		    h2h = api.getH2HByTeamsId(
		            fixtures.getTeams().getAway().getId().toString(),
		            fixtures.getTeams().getHome().getId().toString()
		    );
		    System.out.println("✔ h2h OK");
		} catch (Exception e) {
		    throw new RuntimeException("❌ getH2HByTeamsId failed", e);
		}

		List<Teams> homeTeam;
		try {
		    homeTeam = teams.getTeamInfoById(
		            fixtures.getTeams().getHome().getId().toString()
		    );
		    System.out.println("✔ homeTeam OK");
		} catch (Exception e) {
		    throw new RuntimeException("❌ getTeamInfoById failed", e);
		}

		List<FixtureModel> last5Fixture;
		try {
		    last5Fixture = api.getLastFixturesByTeamId(
		            fixtures.getTeams().getAway().getId().toString(),
		            2023,
		            fixtures.getLeague().getId(),
		            5
		    );
		    System.out.println("✔ last5Fixture OK");
		} catch (Exception e) {
		    throw new RuntimeException("❌ getLastFixturesByTeamId failed", e);
		}

		System.out.println("1");
		FixtureInfoDto info = new FixtureInfoDto();
		System.out.println("2");
		info.setAwayAgeAverange(claculatePlayerAverageAge(awaySquad));
		System.out.println("3");
		info.setAwayCoach(
				Optional.ofNullable(lineup)
	            .filter(list -> !list.isEmpty())
	            .map(List::getLast)
	            .map(Lineups::getCoach)
	            .map(LineupCoach::getName)
	            .orElse("")
				);
		System.out.println("4");
		info.setAwayLastFiveMatches(mapperLastFixtureDto(last5Fixture, fixtures.getTeams().getAway().getId().toString()));
		System.out.println("5");
		info.setAwayHeightAverange("0");
		System.out.println("6");
		info.setHomeAgeAverange(claculatePlayerAverageAge(homeSquad));
		System.out.println("7");
		info.setHomeCoach(
			    Optional.ofNullable(lineup)
			            .filter(list -> !list.isEmpty())
			            .map(List::getFirst)
			            .map(Lineups::getCoach)
			            .map(LineupCoach::getName)
			            .orElse("")
			);

		info.setHomeHeightAverange("0");
		info.setHomeLastFiveMatches(mapperLastFixtureDto(last5Fixture, fixtures.getTeams().getHome().getId().toString()));
		info.setStadium(fixtures.getFixture().getVenue().getName());
		info.setStatu(fixtures.getFixture().getStatus().getShortStatus());
		info.setTime(fixtures.getFixture().getTimestamp());
		info.setVenueCapacity(String.valueOf(homeTeam.getFirst().getVenue().getCapacity()));
		System.out.println("2");
		MatchDetail matchDetail = new MatchDetail();
		matchDetail.setEvents(getEventsByFixtureId(String.valueOf(fixtures.getFixture().getId())));
		matchDetail.setAwaySquad(mapperSquad(awaySquad));
		matchDetail.setFixtureId(id);
		matchDetail.setFixtureInfo(info);
		matchDetail.setFixtureStats(mapperStatisticsToFixtureStats(statics));
		matchDetail.setH2h(mapperH2HDto(h2h));
		matchDetail.setHomeSquad(mapperSquad(homeSquad));
		matchDetail.setLineup(lineup);
		matchDetail.setPlayerStatistics(mapperPlayerStatistics(playerStatistics));

		return matchDetail;
	}

	
	public List<FixtureModel> getLastFixturesResults(String teamId, int season, String leagueId, int countLastes){
		return api.getLastFixturesByTeamId(teamId, season, leagueId, countLastes);
	}
	
	public List<EventsDto> getEventsByFixtureId(String fixtureId) {
		// 1. Events'leri al
		List<Events> events = api.getEventsByFixtureId(fixtureId);

		// 2. Null kontrolü - BU ÇOK ÖNEMLİ!
		if (events == null) {
			return new ArrayList<>(); // Boş liste döndür
		}

		// 3. DTO listesini oluştur - BU DA ÇOK ÖNEMLİ!
		List<EventsDto> eventsDto = new ArrayList<>();

		// 4. Events'leri dönüştür
		for (Events item : events) {
			if (item == null)
				continue; // Null event'i atla

			EventsDto event = new EventsDto();

			// Null kontrollerini ekle
			if (item.getAssist()  != null) {
				event.setAssist(item.getAssist().getName());
			}

			event.setDetail(item.getDetail());

			if (item.getTime() != null) {
				event.setElapsed(item.getTime().getElapsed());
			}

			event.setFixtureId(fixtureId);

			if (item.getPlayer() != null) {
				event.setPlayerId(item.getPlayer().getId());
				event.setPlayerName(item.getPlayer().getName());
			}

			if (item.getTeam() != null) {
				event.setTeamId(String.valueOf(item.getTeam().getId()));
			}

			event.setType(item.getType());

			eventsDto.add(event);
		}

		return eventsDto;
	}

	private List<String> mapperLastFixtureDto(List<FixtureModel> matches, String teamId) {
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

	private List<FixtureH2HDto> mapperH2HDto(List<H2H> matches){
		List<FixtureH2HDto> h2h = new ArrayList<>();
		
		for(H2H item : matches) {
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
	
	private List<PlayerStatisticDto> mapperPlayerStatistics(List<PlayersStatistics> playersStats) {
	    List<PlayerStatisticDto> playersStatistic = new ArrayList<>();
	    
	    if (playersStats == null || playersStats.isEmpty()) {
	        return playersStatistic;
	    }
	    
	    for (PlayersStatistics teamStats : playersStats) {
	        if (teamStats.getPlayers() == null) continue;
	        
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
	
	private List<FixtureStatsDto> mapperStatisticsToFixtureStats(List<TeamStatistics> teamStatsList) {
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
	private List<FixturesListByDate> mapperFixtur(List<FixtureModel> fixtures) {
		List<FixturesListByDate> listFixture = new ArrayList<>();

		for (FixtureModel fixture : fixtures) {
			FixturesListByDate e = new FixturesListByDate();
			e.setId(fixture.getFixture().getId());
			e.setLeague(fixture.getLeague().getName());
			e.setAwayClub(fixture.getTeams().getAway().getName());
			e.setAwayScore(fixture.getGoals().getAway());
			e.setElapsed(fixture.getFixture().getStatus().getElapsed());
			e.setHomeClub(fixture.getTeams().getHome().getName());
			e.setHomeScore(fixture.getGoals().getHome());
			e.setStatu(fixture.getFixture().getStatus().getShortStatus());
			e.setHomeLogo(fixture.getTeams().getHome().getLogo());
			e.setHomeTeamId(fixture.getTeams().getHome().getId());
			e.setAwayLogo(fixture.getTeams().getAway().getLogo());
			e.setAwayTeamId(fixture.getTeams().getAway().getId());
			e.setRound(fixture.getLeague().getRound());
			e.setTime(fixture.getFixture().getDate());
			listFixture.add(e);
		}
		return listFixture;
	}

	private TeamSquadDto mapperSquad(List<TeamSquad> squads) {
		TeamSquadDto squadDto = new TeamSquadDto();

		for (TeamSquad squad : squads) {
			List<PlayerDto> players = new ArrayList<>();
			for (Player player : squad.getPlayers()) {
				PlayerDto p = new PlayerDto();
				p.setId(player.getId());
				p.setAge(player.getAge());
				p.setName(player.getName());
				p.setNumber(player.getNumber());
				p.setPhoto(player.getPhoto());				p.setPosition(player.getPosition());
				players.add(p);
			}
			squadDto.setLogo(squad.getTeam().getLogo());
			squadDto.setSquad(players);
			squadDto.setTeamId(squad.getTeam().getId());
			squadDto.setTeamName(squad.getTeam().getName());
		}
		return squadDto;
	}
	
	private String claculatePlayerAverageAge(List<TeamSquad> squads) {
	    List<Double> allAges = new ArrayList<>();
	    double totalAge = 0.0;
	    int totalPlayers = 0;
	    
	    // Tüm takımlardaki tüm oyuncuların yaşlarını topla
	    for (TeamSquad squad : squads) {
	        if (squad != null && squad.getPlayers() != null) {
	            for (Player player : squad.getPlayers()) {
	                if (player != null && player.getAge() != 0) {
	                    Double age = Double.valueOf(player.getAge());
	                    allAges.add(age);
	                    totalAge += age;
	                    totalPlayers++;
	                }
	            }
	        }
	    }
	    
	    // Eğer oyuncu yoksa
	    if (totalPlayers == 0) {
	        return "0.0"; // veya "N/A" gibi bir değer
	    }
	    
	    // Ortalama hesapla
	    double averageAge = totalAge / totalPlayers;
	    
	    // İsteğe bağlı: Formatla (2 ondalık basamak)
	    return String.format("%.2f", averageAge);
	}
	
	public List<Lineups> getLineupsByFixture(String fixtureId) {
		// 1. Events'leri al
		List<Lineups> lineup = api.getLineupsByFixtureId(fixtureId);

		// 2. Null kontrolü - BU ÇOK ÖNEMLİ!
		if (lineup == null) {
			return new ArrayList<>(); // Boş liste döndür
		}

		return lineup;
	}

	public List<TeamStatistics> getFixtureStatisticsByFixtureId(String fixtureId) {

		// 1. Events'leri al
		List<TeamStatistics> stat = api.getStatisticByFixture(fixtureId);

		// 2. Null kontrolü - BU ÇOK ÖNEMLİ!
		if (stat == null) {
			return new ArrayList<>(); // Boş liste döndür
		}

		return stat;
	}

	public List<PlayersStatistics> getFixturePlayerStatisticsByFixtureId(String fixtureId) {

		// 1. Events'leri al
		List<PlayersStatistics> stat = api.getPlayerStatisticsByFixture(fixtureId);

		// 2. Null kontrolü - BU ÇOK ÖNEMLİ!
		if (stat == null) {
			return new ArrayList<>(); // Boş liste döndür
		}

		return stat;
	}

	public List<H2H> getH2HByTeamsId(String awayTeamId, String homeTeamId) {

		// 1. Events'leri al
		List<H2H> stat = api.getH2HByTeamsId(awayTeamId, homeTeamId);

		// 2. Null kontrolü - BU ÇOK ÖNEMLİ!
		if (stat == null) {
			return new ArrayList<>(); // Boş liste döndür
		}

		return stat;
	}
}
