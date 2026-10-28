package com.APi.LiveScore.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.APi.LiveScore.model.playerAndCoach.Coach;
import com.APi.LiveScore.model.playerAndCoach.Player;
import com.APi.LiveScore.model.playerAndCoach.PlayerStatistics;
import com.APi.LiveScore.model.playerAndCoach.PlayerTransfersApiResponse;
import com.APi.LiveScore.service.controllerService.PlayerExtraService;
import com.APi.LiveScore.service.controllerService.PlayerService;

@RestController
@RequestMapping("/player")
public class PlayerController {

	@Autowired
	private PlayerService service;

	@Autowired
	private PlayerExtraService extra;
	
	@GetMapping("")
	public Player getPlayerById(@RequestParam String id) {
		return service.getPlayerById(id);
	}
	
	@GetMapping("/statistics")
	public List<PlayerStatistics> getPlayerStatisticksById(@RequestParam String id, @RequestParam Integer season) {
		return service.getPlayerStatisticksById(id, season);
	}
	
	@GetMapping("/coach")
	public Coach getCoachByTeamId(@RequestParam String teamId){
		return service.getCoachByTeamId(teamId);
	}
	
	@GetMapping("/seasons")
	public List<Integer> getPlayerSeasonsById(@RequestParam String id) {
		return service.getPlayerSeasonsById(id);
	}
	
	@GetMapping("/transfers")
	public List<PlayerTransfersApiResponse.PlayerTransfers.Transfer> getPlayerTransfersById(@RequestParam String id) {
		return service.getPlayerTransferssById(id);
	}

	/** Kupalar: [{league, country, season, place}] — en yeni sezon önce */
	@GetMapping("/trophies")
	public List<Map<String, Object>> getPlayerTrophies(@RequestParam String id) {
		return extra.getTrophies(id);
	}

	/** Sakatlık / ceza geçmişi: [{type, start, end}] — end null ise hâlâ devam ediyor */
	@GetMapping("/sidelined")
	public List<Map<String, Object>> getPlayerSidelined(@RequestParam String id) {
		return extra.getSidelined(id);
	}

	/** Oynadığı kulüpler: [{team:{id,name,logo}, seasons:[2025,2024,...]}] */
	@GetMapping("/teams")
	public List<Map<String, Object>> getPlayerTeams(@RequestParam String id) {
		return extra.getTeams(id);
	}

	/** Takımının son maçları ve oyuncunun o maçlardaki puanı/dakikası/golü/asisti */
	@GetMapping("/recent")
	public List<Map<String, Object>> getPlayerRecentMatches(@RequestParam String id, @RequestParam String teamId,
			@RequestParam(defaultValue = "5") int last) {
		return extra.getRecentMatches(id, teamId, last);
	}
}
