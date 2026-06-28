package com.APi.LiveScore.persistence.service;

import com.APi.LiveScore.model.playerAndCoach.Player;
import com.APi.LiveScore.persistence.entity.PlayerList;
import com.APi.LiveScore.persistence.entity.TeamList;
import com.APi.LiveScore.persistence.repository.PlayerRepository;
import com.APi.LiveScore.persistence.repository.TeamRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service // bu sinif veritabaniya oyuncu ekliyor 
public class PlayerSyncService {

    @Autowired
    private PlayerRepository playerRepository;

    @Autowired
    private TeamRepository teamRepository;

    @Transactional
    public void syncSquad(Long teamId, List<Player> apiPlayers) {
        // Önce takımı bulalım ki oyuncuları ona bağlayabilelim
        TeamList team = teamRepository.findById(teamId)
                .orElseThrow(() -> new RuntimeException("Takım bulunamadı: " + teamId));

        for (Player dto : apiPlayers) {
            // Oyuncu varsa güncelle, yoksa yeni oluştur (Upsert)
            PlayerList player = playerRepository.findById(Long.valueOf( dto.getId()))
                    .orElse(new PlayerList());

            player.setId(Long.valueOf(dto.getId()));
            player.setName(dto.getName());
            player.setPosition(dto.getPosition());
            player.setPhotoUrl(dto.getPhoto());
            player.setTeam(team); // Oyuncuyu takıma bağladık (FK)

            playerRepository.save(player);
        }
    }
}