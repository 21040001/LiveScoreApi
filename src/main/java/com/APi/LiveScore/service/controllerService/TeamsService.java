package com.APi.LiveScore.service.controllerService;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import com.APi.LiveScore.dto.PlayerDto;
import com.APi.LiveScore.dto.TeamSquadDto;
import com.APi.LiveScore.model.TeamDto;
import com.APi.LiveScore.model.league.League;
import com.APi.LiveScore.model.league.Leagues;
import com.APi.LiveScore.model.playerAndCoach.Player;
import com.APi.LiveScore.model.teamsModel.TeamSquad;
import com.APi.LiveScore.model.teamsModel.TeamStatistics;
import com.APi.LiveScore.model.teamsModel.Teams;
import com.APi.LiveScore.service.apiService.TeamsDataService;

@Service
public class TeamsService {

	@Autowired
	private TeamsDataService dataService;
	@Autowired
	private LeagueService leagueService;
	
	@Cacheable(value = "teamInfoCacheById", key = "#id")
	public List<Teams> getTeamInfoById(String id) {
		return dataService.getTeamById(id).block();
	}
	
	@Cacheable(value = "teamSquadCacheById", key = "#id")
	public List<TeamSquad> getTeamSquad(String id) {
		return dataService.getSquadByTeamId(id).block();
	}
	
	@Cacheable(value = "teamSattisticsCacheById", key = "#teamId + '|' + #season")
	public List<TeamStatistics> getTeamStatisticsByIdAndSeasonAndLeague(String teamId, int season) {
		List<League> leagues= leagueService.getActiveLeaguesByTeamAndSeason(Integer.valueOf(teamId));
		List<TeamStatistics> listStat=new ArrayList<>();
		
		for (League l : leagues) {
			TeamStatistics statistics =	dataService.getTeamStatisticsByIdAndSeasonAndLeague(teamId, season, String.valueOf(l.getId())).block();
			listStat.add(statistics);
		}
		
		return listStat;
	}
	
	@Cacheable(value = "teamDtoInfoCacheById", key = "#id")
	public TeamDto getTeamInfo(String id) {
		List<Teams> teams = getTeamInfoById(id);
		List<TeamSquad> squ = getTeamSquad(id);
		return mapperTeamDto(teams, squ);
	}
	
	
	private TeamDto mapperTeamDto(List<Teams> team, List<TeamSquad> squad) {
		TeamDto t = new TeamDto();
		List<PlayerDto> players = new ArrayList<>();

		for (TeamSquad a : squad) {
			
			for (Player player : a.getPlayers()) {
				PlayerDto p = new PlayerDto();
				p.setId(player.getId());
				p.setAge(player.getAge());
				p.setName(player.getName());
				p.setNumber(player.getNumber());
				p.setPhoto(player.getPhoto());				p.setPosition(player.getPosition());
				players.add(p);
			}
		}
		
		t.setTeamId(team.getFirst().getTeam().getId());
		t.setTeamName(team.getFirst().getTeam().getName());
		t.setStadium(team.getFirst().getVenue().getName());
		t.setSquad(players);
		t.setShortName(team.getFirst().getTeam().getCode());
		t.setLogo(team.getFirst().getTeam().getLogo());
		t.setFounded(team.getFirst().getTeam().getFounded());
		t.setCountry(team.getFirst().getTeam().getCountry());
		t.setCoach(null);
		t.setCapacity(team.getFirst().getVenue().getCapacity());
		t.setCity(team.getFirst().getVenue().getCity());
		t.setVenueImage(team.getFirst().getVenue().getImage());
		t.setSurface(team.getFirst().getVenue().getSurface());
		t.setNational(team.getFirst().getTeam().isNational());
		
		return t;
	}
	
}
