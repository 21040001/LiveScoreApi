package com.APi.LiveScore.controller;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.hamcrest.Matchers.nullValue;

import com.APi.LiveScore.model.playerAndCoach.Coach;
import com.APi.LiveScore.model.playerAndCoach.Player;
import com.APi.LiveScore.model.playerAndCoach.PlayerStatistics;
import com.APi.LiveScore.model.playerAndCoach.PlayerTransfersApiResponse;
import com.APi.LiveScore.service.controllerService.PlayerExtraService;
import com.APi.LiveScore.service.controllerService.PlayerService;

@WebMvcTest(PlayerController.class)
public class PlayerControllerTest {
	
	@Autowired
	private MockMvc mvc;

	@MockitoBean
	private PlayerService service;

	@MockitoBean
	private PlayerExtraService extra; 
	
	
	@Test
	void getPlayer_returnsPlayerAsJson() throws Exception{
		
		Player player = new Player();
		player.setName("Davronbek");
		player.setId("12");
		when(service.getPlayerById("12")).thenReturn(player);
		
		mvc.perform(get("/player").param("id", "12")).andExpect(status().isOk()).andExpect(jsonPath("$.id").value("12")).andExpect(jsonPath("$.name").value("Davronbek"));
		
		verify(service).getPlayerById("12");
		
	}
	
	@Test
	void getPlayer_withoutParam_returns400() throws Exception{
		mvc.perform(get("/player")).andExpect(status().isBadRequest());
		verify(service, never()).getPlayerById(anyString());
	}
	
	@Test
	void getPlayerStatistics_returnAsListOfPlayerStatistics() throws Exception{
		
		PlayerStatistics p1 = new PlayerStatistics();
		Player player = new Player();
		player.setName("Davronbek");
		player.setId("12");
		p1.setPlayer(player);
		List<PlayerStatistics> list=new ArrayList<>();
		list.add(p1);
		
		when(service.getPlayerStatisticksById("12", 2026)).thenReturn(list);
		
		mvc.perform(get("/player/statistics")
				.param("id", "12")
				.param("season", "2026"))
		.andExpect(status().isOk())
		.andExpect(jsonPath("$").isArray())
		.andExpect(jsonPath("$.length()").value(1));
		
	}
	
	
	@Test
	void getCoach_returnAsJson()throws Exception{
		Coach c = new Coach();
		c.setId(12);
		c.setName("Davronbek");
		
		when(service.getCoachByTeamId("12")).thenReturn(c);
		
		mvc.perform(get("/player/coach")
				.param("teamId", "12"))
		.andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Davronbek"))
		.andExpect(jsonPath("$.id").value("12"));
		
		verify(service).getCoachByTeamId("12");
	}
	
	
	/*
	 * @GetMapping("/seasons")
	public List<Integer> getPlayerSeasonsById(@RequestParam String id) {
		return service.getPlayerSeasonsById(id);
	}
	 */
	
	@Test
	void getSeassons_returnListJson() throws Exception{
		List<Integer> l = new ArrayList<>();
		l.add(2026);
		
		when(service.getPlayerSeasonsById("12")).thenReturn(l);
		
		mvc.perform(get("/player/seasons").param("id", "12"))
		.andExpect(status().isOk())
		.andExpect(jsonPath("$.length()").value(1));
	}
	
	
	@Test
	void getTransfers_returnsTransfersAsJson() throws Exception {
	    PlayerTransfersApiResponse.PlayerTransfers.Transfer t =
	            new PlayerTransfersApiResponse.PlayerTransfers.Transfer();
	    t.setDate("2024-07-01");
	    t.setType("Free");

	    when(service.getPlayerTransferssById("12")).thenReturn(List.of(t));

	    mvc.perform(get("/player/transfers").param("id", "12"))
	       .andExpect(status().isOk())
	       .andExpect(jsonPath("$.length()").value(1))
	       .andExpect(jsonPath("$[0].date").value("2024-07-01"))
	       .andExpect(jsonPath("$[0].type").value("Free"));

	    verify(service).getPlayerTransferssById("12");
	}

	@Test
	void getTrophies_returnsTrophiesAsJson() throws Exception {
	    Map<String, Object> trophy = Map.of(
	            "league", "Premier League",
	            "country", "England",
	            "season", "2023/2024",
	            "place", "Winner");

	    when(extra.getTrophies("12")).thenReturn(List.of(trophy));

	    mvc.perform(get("/player/trophies").param("id", "12"))
	       .andExpect(status().isOk())
	       .andExpect(jsonPath("$[0].league").value("Premier League"))
	       .andExpect(jsonPath("$[0].place").value("Winner"));

	    verify(extra).getTrophies("12");
	}

	@Test
	void getSidelined_ongoingInjury_returnsNullEnd() throws Exception {
	    // Map.of() null kabul etmez, bu yüzden HashMap kullanıyoruz
	    Map<String, Object> injury = new HashMap<>();
	    injury.put("type", "Knee Injury");
	    injury.put("start", "2026-11-20");
	    injury.put("end", null);                      // sakatlık devam ediyor

	    when(extra.getSidelined("12")).thenReturn(List.of(injury));

	    mvc.perform(get("/player/sidelined").param("id", "12"))
	       .andExpect(status().isOk())
	       .andExpect(jsonPath("$[0].type").value("Knee Injury"))
	       .andExpect(jsonPath("$[0].end").value(nullValue()));

	    verify(extra).getSidelined("12");
	}

	@Test
	void getTeams_returnsNestedTeamAndSeasons() throws Exception {
	    Map<String, Object> club = Map.of(
	            "team", Map.of("id", 33, "name", "Manchester United", "logo", "logo.png"),
	            "seasons", List.of(2025, 2024));

	    when(extra.getTeams("12")).thenReturn(List.of(club));

	    mvc.perform(get("/player/teams").param("id", "12"))
	       .andExpect(status().isOk())
	       .andExpect(jsonPath("$[0].team.name").value("Manchester United"))
	       .andExpect(jsonPath("$[0].seasons.length()").value(2))
	       .andExpect(jsonPath("$[0].seasons[0]").value(2025));

	    verify(extra).getTeams("12");
	}

	@Test
	void getRecent_withAllParams_passesThemToService() throws Exception {
	    Map<String, Object> match = Map.of("rating", "7.8", "minutes", 90, "goals", 1);
	    when(extra.getRecentMatches("12", "33", 3)).thenReturn(List.of(match));

	    mvc.perform(get("/player/recent")
	            .param("id", "12")
	            .param("teamId", "33")
	            .param("last", "3"))
	       .andExpect(status().isOk())
	       .andExpect(jsonPath("$[0].minutes").value(90))
	       .andExpect(jsonPath("$[0].goals").value(1));

	    verify(extra).getRecentMatches("12", "33", 3);
	}

	@Test
	void getRecent_withoutLast_usesDefault5() throws Exception {
	    mvc.perform(get("/player/recent")
	            .param("id", "12")
	            .param("teamId", "33"))           // "last" gönderilmedi
	       .andExpect(status().isOk());

	    verify(extra).getRecentMatches("12", "33", 5);   // varsayılan değer 5 olmalı
	}

	@Test
	void getRecent_withoutTeamId_returns400() throws Exception {
	    mvc.perform(get("/player/recent").param("id", "12"))
	       .andExpect(status().isBadRequest());

	    verify(extra, never()).getRecentMatches(anyString(), anyString(), anyInt());
	}

	@Test
	void getRecent_withNonNumericLast_returns400() throws Exception {
	    mvc.perform(get("/player/recent")
	            .param("id", "12")
	            .param("teamId", "33")
	            .param("last", "abc"))
	       .andExpect(status().isBadRequest());

	    verify(extra, never()).getRecentMatches(anyString(), anyString(), anyInt());
	}
}
