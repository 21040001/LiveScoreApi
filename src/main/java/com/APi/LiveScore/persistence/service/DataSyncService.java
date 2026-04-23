package com.APi.LiveScore.persistence.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.APi.LiveScore.persistence.entity.TeamList;
import com.APi.LiveScore.persistence.repository.TeamRepository;

@Service
public class DataSyncService {

    @Autowired
    private TeamRepository teamRepository;

    @Transactional
    public void syncTeam(Long apiId, String teamName, String logo) {
        // 1. Veritabanında bu takım var mı diye bak
        teamRepository.findById(apiId).ifPresentOrElse(
            existingTeam -> {
                // Varsa bilgilerini güncelle (Logo değişmiş olabilir)
                existingTeam.setName(teamName);
                existingTeam.setLogoUrl(logo);
                teamRepository.save(existingTeam);
            },
            () -> {
                // Yoksa yeni oluştur
                TeamList newTeam = new TeamList();
                newTeam.setTeamId(apiId);
                newTeam.setName(teamName);
                newTeam.setLogoUrl(logo);
                teamRepository.save(newTeam);
            }
        );
    }
}