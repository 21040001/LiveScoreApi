package com.APi.LiveScore.persistence.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.APi.LiveScore.persistence.entity.LeagueList;
import com.APi.LiveScore.persistence.entity.PlayerJson;
import com.APi.LiveScore.persistence.entity.PlayerList;
import com.APi.LiveScore.persistence.entity.SettingJson;
import com.APi.LiveScore.persistence.entity.TeamJson;
import com.APi.LiveScore.persistence.entity.TeamList;
import com.APi.LiveScore.persistence.entity.UserConfig;
import com.APi.LiveScore.persistence.service.FavoriteService;
import com.APi.LiveScore.persistence.service.PlayerSeedService;

@RestController
@RequestMapping("/favorites")
@CrossOrigin(origins = "*")
public class FavoriteController {

    private final FavoriteService favoriteService;
    private final PlayerSeedService playerSeedService;

    public FavoriteController(FavoriteService favoriteService, PlayerSeedService playerSeedService) {
        this.favoriteService = favoriteService;
        this.playerSeedService = playerSeedService;
    }

    @GetMapping("/all")
    public ResponseEntity<List<UserConfig>> getAllFavorites() {
        return ResponseEntity.ok(favoriteService.getAllFavorites());
    }
    
    @PostMapping("/add")
    public ResponseEntity<String> addUser(@RequestBody UserConfig request) {
        // İş mantığını servise paslıyoruz
        favoriteService.addUserFavorite(request);
        return ResponseEntity.ok("Favori başarıyla eklendi ve bildirimler aktif edildi.");
    }

    @GetMapping("/user")
    public ResponseEntity<List<TeamList>> getUserFavorites(@RequestParam String deviceId) {
    	List<TeamList> userConfig = favoriteService.getAllFavoriTeamById(deviceId);
        return ResponseEntity.ok(userConfig);
    }
    
    @GetMapping("/user/players")
    public ResponseEntity<List<PlayerList>> getUserFavoritesPlayers(@RequestParam String deviceId) {
    	List<PlayerList> userConfig = favoriteService.getAllFavoriPlayerById(deviceId);
        return ResponseEntity.ok(userConfig);
    }
    
    @GetMapping("/user/leagues")
    public ResponseEntity<List<LeagueList>> getUserFavoritesLeagues(@RequestParam String deviceId) {
    	List<LeagueList> userConfig = favoriteService.getAllFavoriLeagueById(deviceId);
        return ResponseEntity.ok(userConfig);
    }

    @PostMapping("/teams")
    public ResponseEntity<String> addTeamToFavorites(
            @RequestParam String deviceId,
            @RequestBody TeamJson team) {
        favoriteService.addTeamToUserTeamList(deviceId, team);
        return ResponseEntity.ok("Takım favorilere eklendi.");
    }

    // DÜZELTİLDİ: removeTeamFromUserTeamList çağrılıyor
    @DeleteMapping("/teams")
    public ResponseEntity<String> removeTeamFromFavorites(
            @RequestParam String deviceId,
            @RequestParam Integer teamId) {
        favoriteService.removeTeamFromUserTeamList(deviceId, teamId);
        return ResponseEntity.ok("Takım favorilerden çıkarıldı.");
    }

    @PostMapping("/players")
    public ResponseEntity<String> addPlayerToFavorites(
            @RequestParam String deviceId,
            @RequestBody PlayerJson player) {
        favoriteService.addPlayerToUserPlayerList(deviceId, player);
        return ResponseEntity.ok("Oyuncu favorilere eklendi.");
    }

    @DeleteMapping("/players")
    public ResponseEntity<String> removePlayerFromFavorites(
            @RequestParam String deviceId,
            @RequestParam Integer playerId) {
        favoriteService.removePlayerFromUserPlayerList(deviceId, playerId);
        return ResponseEntity.ok("Oyuncu favorilerden çıkarıldı.");
    }
    
    @PostMapping("/leagues")
    public ResponseEntity<String> addLeagueToFavorites(
            @RequestParam String deviceId,
            @RequestBody LeagueList league) {
        favoriteService.addLeagueToUserLeagueList(deviceId, league);
        return ResponseEntity.ok("Oyuncu favorilere eklendi.");
    }

    @DeleteMapping("/leagues")
    public ResponseEntity<String> removeLeagueFromFavorites(
            @RequestParam String deviceId,
            @RequestParam Integer leagueId) {
        favoriteService.removeLeagueFromUserLeagueList(deviceId, leagueId);
        return ResponseEntity.ok("Oyuncu favorilerden çıkarıldı.");
    }

    /* ===== Bildirim ayarları ===== */

    @GetMapping("/settings")
    public ResponseEntity<SettingJson> getSettings(@RequestParam String deviceId) {
        SettingJson settings = favoriteService.getSettings(deviceId);
        // Kayıt yoksa varsayılan (hepsi açık) ayarları dön
        return ResponseEntity.ok(settings != null ? settings : new SettingJson());
    }

    @PutMapping("/settings")
    public ResponseEntity<SettingJson> updateSettings(@RequestParam String deviceId, @RequestBody SettingJson settings) {
        return ResponseEntity.ok(favoriteService.updateSettings(deviceId, settings));
    }

    @GetMapping("/tokens/player")
    public ResponseEntity<List<String>> getTokensByPlayerId(@RequestParam int playerId) {
        return ResponseEntity.ok(favoriteService.getTokensByPlayerId(playerId));
    }

    @GetMapping("/tokens/team")
    public ResponseEntity<List<String>> getTokensByTeamId(@RequestParam int teamId) {
        return ResponseEntity.ok(favoriteService.getTokensByTeamId(teamId));
    }

    @PostMapping("/seed/players")
    public ResponseEntity<String> fillMajorLeagues() {
        List<Integer> majorLeagueIds = List.of(203, 39, 140);
        for (Integer leagueId : majorLeagueIds) {
            playerSeedService.seedPlayersByLeague(leagueId);
        }
        return ResponseEntity.ok("Player seed işlemi tamamlandı.");
    }
}