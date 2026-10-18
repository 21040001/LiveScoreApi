package com.APi.LiveScore.persistence.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.APi.LiveScore.persistence.entity.LeagueList;
import com.APi.LiveScore.persistence.entity.PlayerJson;
import com.APi.LiveScore.persistence.entity.PlayerList;
import com.APi.LiveScore.persistence.entity.SettingJson;
import com.APi.LiveScore.notification.NotificationType;
import com.APi.LiveScore.persistence.entity.TeamJson;
import com.APi.LiveScore.persistence.entity.TeamList;
import com.APi.LiveScore.persistence.entity.UserConfig;
import com.APi.LiveScore.persistence.repository.UserStorageService;

@Service
public class FavoriteService {
    @Autowired
    private UserStorageService userStorageService;
    
    public List<UserConfig> getAllFavorites(){
        return userStorageService.getUserWrapper();
    }
    
    public void addUserFavorite(UserConfig userfavorite) {
        userStorageService.saveOrUpdateUser(userfavorite);
    }
    
    public List<TeamList> getAllFavoriTeamById(String deviceId) {
        return userStorageService.getAllFavoriTeamById(deviceId);
    }
    
    public List<PlayerList> getAllFavoriPlayerById(String deviceId) {
        return userStorageService.getAllFavoriPlayerById(deviceId);
    }
    
    public List<LeagueList> getAllFavoriLeagueById(String deviceId) {
        return userStorageService.getAllFavoriLeagueById(deviceId);
    }
    
    public void addTeamToUserTeamList(String userId, TeamJson team) {
        userStorageService.addTeamToFavorites(userId, team);
    }
    
    public void addPlayerToUserPlayerList(String userId, PlayerJson player) {
        userStorageService.addPlayerToFavorites(userId, player);
    }
    
    public void removePlayerFromUserPlayerList(String userId, Integer playerId) {
        userStorageService.removePlayerFromFavorites(userId, playerId);
    }
    
    public void addLeagueToUserLeagueList(String userId, LeagueList player) {
        userStorageService.addLeagueToFavorites(userId, player);
    }
    
    public void removeLeagueFromUserLeagueList(String userId, Integer playerId) {
        userStorageService.removeLeagueFromFavorites(userId, playerId);
    }
    
    // DÜZELTİLDİ: Doğru depo metodu çağrılıyor (removeTeamFromFavorites)
    public void removeTeamFromUserTeamList(String userId, Integer teamId) {
        userStorageService.removeTeamFromFavorites(userId, teamId);
    }
    
    // Eski imzalar: sadece ana bildirim anahtarına bakar
    public List<String> getTokensByTeamId(int teamId){
        return getTokensByTeamId(teamId, NotificationType.ANY);
    }

    public List<String> getTokensByPlayerId(int playerId){
        return getTokensByPlayerId(playerId, NotificationType.ANY);
    }

    public List<String> getTokensByLeagueId(long leagueId){
        return getTokensByLeagueId(leagueId, NotificationType.ANY);
    }

    // Tür bazlı: kullanıcının o bildirim türünü kapatıp kapatmadığına da bakar
    public List<String> getTokensByTeamId(int teamId, NotificationType type){
        return userStorageService.getTokensByFavoriteTeam(teamId, type.name());
    }

    public List<String> getTokensByPlayerId(int playerId, NotificationType type){
        return userStorageService.getTokensByFavoritePlayer(playerId, type.name());
    }

    public List<String> getTokensByLeagueId(long leagueId, NotificationType type){
        return userStorageService.getTokensByFavoriteLeague(leagueId, type.name());
    }

    public SettingJson getSettings(String deviceId) {
        return userStorageService.getSettings(deviceId);
    }

    public SettingJson updateSettings(String deviceId, SettingJson settings) {
        return userStorageService.updateSettings(deviceId, settings);
    }
}
