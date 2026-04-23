package com.APi.LiveScore.persistence.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.APi.LiveScore.persistence.entity.PlayerJson;
import com.APi.LiveScore.persistence.entity.TeamJson;
import com.APi.LiveScore.persistence.entity.UserConfig;
import com.APi.LiveScore.persistence.service.FavoriteService;
import com.APi.LiveScore.persistence.service.PlayerSeedService;

@RestController
@RequestMapping("/favorites")
public class FavoriteController {
	
	@Autowired
	private final FavoriteService favoriteService;
	
	@Autowired
	private PlayerSeedService service;
	
	public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }
	
	@GetMapping("/all")
    public List<UserConfig> addFavorite() {
        // İş mantığını servise paslıyoruz
        return favoriteService.getAllFavorites();
    }
	
	@PostMapping("/add")
    public ResponseEntity<String> addUser(@RequestBody UserConfig request) {
        // İş mantığını servise paslıyoruz
        favoriteService.addUserFavorite(request);
        return ResponseEntity.ok("Favori başarıyla eklendi ve bildirimler aktif edildi.");
    }

	@PostMapping("/add/team")
    public ResponseEntity<String> addTeam(@RequestParam String userId, @RequestBody TeamJson request) {
        // İş mantığını servise paslıyoruz
        favoriteService.addTeamToUserTeamList(userId, request);
        return ResponseEntity.ok("Favori Team başarıyla eklendi ve bildirimler aktif edildi.");
    }
	
	@PostMapping("/add/player")
    public ResponseEntity<String> addPlayer(@RequestParam String userId, @RequestBody PlayerJson request) {
		// İş mantığını servise paslıyoruz
        favoriteService.addPlayerToUserPlayerList(userId, request);
        return ResponseEntity.ok("Favori Player başarıyla eklendi ve bildirimler aktif edildi.");
    }

	@GetMapping("/tokens/player")
    public List<String> getTokensByPlayerId(@RequestParam int playerId) {
        // İş mantığını servise paslıyoruz
        return favoriteService.getTokensByPlayerId(playerId);
    }
	
	@GetMapping("/tokens/team")
    public List<String> getTokensByTeamId(@RequestParam int teamId) {
        return favoriteService.getTokensByTeamId(teamId);
    }
	
	@GetMapping("/put/player")
	public void fillMajorLeagues() {
	    // 1. Süper Lig (203), Premier Lig (39) gibi ID'leri döngüye al
	    List<Integer> majorLeagueIds = List.of(/*203, 39, 140, 135, 78,*/ 61, 88, 307, 253); 

	    for (Integer leagueId : majorLeagueIds) {
	    	service.seedPlayersByLeague(leagueId);
	    }
	 
	
	    }
}