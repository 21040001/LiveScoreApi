package com.APi.LiveScore.persistence.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.APi.LiveScore.model.teamsModel.TeamSquad;
import com.APi.LiveScore.model.teamsModel.Teams;
import com.APi.LiveScore.service.apiService.TeamsDataService;

@Service
public class PlayerSeedService {
    
    @Autowired
    private TeamsDataService apiService; // API-Football isteklerini atan servisin
    @Autowired
    private PlayerSyncService service;

    public void seedPlayersByLeague(int leagueId) {
        // 1. Veritabanındaki bu lige ait tüm takımları getir
        List<Teams> teams = apiService.getTeamByLeague(String.valueOf(leagueId), 2025).block();

        for (Teams team : teams) {
            // 2. Her takım için API'den kadroyu çek (/players/squads?team=ID)
        	List<TeamSquad> squad = apiService.getSquadByTeamId(String.valueOf(team.getTeam().getId())).block();
            
            for (TeamSquad p : squad) {
                // 3. Oyuncuyu kaydet veya güncelle (Upsert)
            	service.syncSquad(Long.valueOf(team.getTeam().getId()), p.getPlayers());
            }
            // API Rate Limit (Saniyede 10 istek hakkın varsa)
            try { Thread.sleep(150); } catch (InterruptedException e) {}
        }
    }
}