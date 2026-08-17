package com.APi.LiveScore.persistence.service; // Paket adını projenize göre kontrol edin

import com.APi.LiveScore.persistence.entity.LeagueList;
import com.APi.LiveScore.persistence.entity.PlayerList;
import com.APi.LiveScore.persistence.entity.TeamList;
import com.APi.LiveScore.persistence.repository.LeagueRepository;
import com.APi.LiveScore.persistence.repository.PlayerRepository;
import com.APi.LiveScore.persistence.repository.TeamRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SearchService {

    @Autowired
    private TeamRepository teamRepository;

    @Autowired
    private PlayerRepository playerRepository;

    @Autowired
    private LeagueRepository leagueRepository;
    
    /**
     * Takımları isme göre sayfalı olarak arar.
     */
    public List<TeamList> searchTeams(String query, int page, int size) {
        if (query == null || query.trim().isEmpty()) {
            return List.of();
        }

        String cleanQuery = query.trim();
        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        
        Page<TeamList> resultPage = teamRepository.findByNameContainingIgnoreCase(cleanQuery, pageable);
        return resultPage.getContent();
    }

    /**
     * Oyuncuları isme göre sayfalı olarak arar.
     */
    public List<PlayerList> searchPlayers(String query, int page, int size) {
        if (query == null || query.trim().isEmpty()) {
            return List.of();
        }

        // 1. Sorguyu temizle
        String cleanQuery = query.trim();

        // 2. Sayfalama: Oyuncuları isme göre sırala
        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());

        // 3. Repository'den oyuncuları çek
        // Not: PlayerRepository'de 'findByNameContainingIgnoreCase' metodunun olduğundan emin olun
        Page<PlayerList> resultPage = playerRepository.findByNameContainingIgnoreCase(cleanQuery, pageable);

        // 4. Listeyi dön
        return resultPage.getContent();
    }
    
    public List<LeagueList> searchLeagues(String query, int page, int size) {
        if (query == null || query.trim().isEmpty()) {
            return List.of();
        }

        // 1. Sorguyu temizle
        String cleanQuery = query.trim();

        // 2. Sayfalama: Oyuncuları isme göre sırala
        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());

        // 3. Repository'den oyuncuları çek
        // Not: PlayerRepository'de 'findByNameContainingIgnoreCase' metodunun olduğundan emin olun
        Page<LeagueList> resultPage = leagueRepository.findByNameContainingIgnoreCase(cleanQuery, pageable);

        // 4. Listeyi dön
        return resultPage.getContent();
    }
}