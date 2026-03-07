package com.APi.LiveScore.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.APi.LiveScore.model.playerAndCoach.Coach;
import com.APi.LiveScore.model.playerAndCoach.Player;
import com.APi.LiveScore.model.playerAndCoach.PlayerStatistics;
import com.APi.LiveScore.model.playerAndCoach.PlayerTransfersApiResponse;
import com.APi.LiveScore.service.controllerService.PlayerService;

@RestController
@RequestMapping("/player")
public class PlayerController {

	@Autowired
	private PlayerService service;
	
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
}
