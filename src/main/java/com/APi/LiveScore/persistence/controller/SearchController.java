package com.APi.LiveScore.persistence.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.APi.LiveScore.persistence.entity.LeagueList;
import com.APi.LiveScore.persistence.entity.PlayerList;
import com.APi.LiveScore.persistence.entity.TeamList;
import com.APi.LiveScore.persistence.service.SearchService;

@RestController
@RequestMapping("/search")
public class SearchController {

    @Autowired
    private SearchService searchService;

    @GetMapping("/teams")
    public ResponseEntity<List<TeamList>> search(
            @RequestParam String q,
            @RequestParam(defaultValue = "0") int page) {
        
        // Her seferinde 20 sonuç dönmesi idealdir
        List<TeamList> results = searchService.searchTeams(q, page, 20);
        return ResponseEntity.ok(results);
    }
    
    @GetMapping("/leagues")
    public ResponseEntity<List<LeagueList>> searchLeague(
            @RequestParam String q,
            @RequestParam(defaultValue = "0") int page) {
        
        // Her seferinde 20 sonuç dönmesi idealdir
        List<LeagueList> results = searchService.searchLeagues(q, page, 20);
        return ResponseEntity.ok(results);
    }
    
    @GetMapping("/players")
    public ResponseEntity<List<PlayerList>> searchPlayer(
            @RequestParam String q,
            @RequestParam(defaultValue = "0") int page) {
        
        // Her seferinde 20 sonuç dönmesi idealdir
        List<PlayerList> results = searchService.searchPlayers(q, page, 20);;
        return ResponseEntity.ok(results);
    }
}
