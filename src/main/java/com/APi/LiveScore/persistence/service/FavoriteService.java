package com.APi.LiveScore.persistence.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.APi.LiveScore.persistence.entity.PlayerJson;
import com.APi.LiveScore.persistence.entity.TeamJson;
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
	
	public void addTeamToUserTeamList(String userId, TeamJson team) {
		userStorageService.addTeamToFavorites(userId, team);
	}
	
	public void addPlayerToUserPlayerList(String userId, PlayerJson player) {
		userStorageService.addPlayerToFavorites(userId, player);
	}
	
	public List<String> getTokensByTeamId(int teamId){
		return userStorageService.getTokensByFavoriteTeam(teamId);
	}
	
	public List<String> getTokensByPlayerId(int playerId){
		return userStorageService.getTokensByFavoritePlayer(playerId);
	}


	
}
