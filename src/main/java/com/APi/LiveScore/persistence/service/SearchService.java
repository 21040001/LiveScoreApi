package com.APi.LiveScore.persistence.service; // Paket adını projenize göre kontrol edin

import com.APi.LiveScore.persistence.entity.LeagueList;
import com.APi.LiveScore.persistence.entity.PlayerList;
import com.APi.LiveScore.persistence.entity.TeamList;
import com.APi.LiveScore.persistence.repository.LeagueRepository;
import com.APi.LiveScore.persistence.repository.PlayerRepository;
import com.APi.LiveScore.persistence.repository.TeamRepository;
import com.APi.LiveScore.dto.FixturesListByDate;
import com.APi.LiveScore.service.controllerService.FixtureService;
import java.text.Normalizer;
import java.util.*;
import java.util.stream.Collectors;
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
    
    @Autowired
    private FixtureService fixtureService;
    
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
    
    /**
     * Maç arama: önce o günün maçlarında (cache) arar,
     * sonuç yoksa DB'deki takımlardan yola çıkıp sonraki/son maçları getirir.
     * "gala fener" gibi çok kelimeli aramada her kelime home/away/lig adlarından birinde geçmeli.
     */
    public List<FixturesListByDate> searchMatches(String query, String date, String timezone, int page, int size) {
        if (query == null || query.trim().length() < 2) return List.of();

        String[] terms = normalize(query).split("\\s+");

        // 1) Günün maçları içinde ara
        List<FixturesListByDate> dayMatches;
        try {
            dayMatches = fixtureService.getFixturesByDate(date, timezone);
        } catch (Exception e) {          // FixtureDataService boş listede exception fırlatıyor
            dayMatches = List.of();
        }

        List<FixturesListByDate> result = dayMatches.stream()
                .filter(m -> matchesAll(m, terms))
                .collect(Collectors.toList());

        // 2) Bulunamadıysa: takım tablosundan bul -> takımın sonraki + son maçları
        if (result.isEmpty()) {
            Page<TeamList> teams = teamRepository.findByNameContainingIgnoreCase(
                    query.trim(), PageRequest.of(0, 3));
            Map<String, FixturesListByDate> unique = new LinkedHashMap<>();
            for (TeamList t : teams.getContent()) {
                String id = String.valueOf(t.getTeamId());
                fixtureService.getNextThreeFixturesById(id, timezone).forEach(f -> unique.putIfAbsent(f.getId(), f));
                fixtureService.getLastFiveFixturesById(id, timezone).forEach(f -> unique.putIfAbsent(f.getId(), f));
            }
            result = new ArrayList<>(unique.values());
        }

        // Tarihe göre sırala + sayfalama
        result.sort(Comparator.comparing(FixturesListByDate::getDate,
                Comparator.nullsLast(Comparator.naturalOrder())));
        int from = page * size;
        if (from >= result.size() || from < 0) return List.of();
        return result.subList(from, Math.min(from + size, result.size()));
    }

    private boolean matchesAll(FixturesListByDate m, String[] terms) {
        String haystack = normalize(
                nz(m.getHomeClub()) + " " + nz(m.getAwayClub()) + " " +
                nz(m.getLeague()) + " " + nz(m.getCountry()));
        for (String t : terms) {
            if (!haystack.contains(t)) return false;
        }
        return true;
    }

    // "Beşiktaş" -> "besiktas", "Fenerbahçe" -> "fenerbahce" (aksan/Türkçe karakter duyarsız)
    private String normalize(String s) {
        String n = Normalizer.normalize(s.toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return n.replace('ı', 'i');
    }

    private String nz(String s) { return s == null ? "" : s; }
}