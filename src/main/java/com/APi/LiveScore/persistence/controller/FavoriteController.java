package com.APi.LiveScore.persistence.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.APi.LiveScore.persistence.entity.UserFavorite;
import com.APi.LiveScore.persistence.service.FavoriteService;

@RestController
@RequestMapping("/api/v1/favorites")
public class FavoriteController {

    private final FavoriteService favoriteService;

    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    @PostMapping("/add")
    public ResponseEntity<String> addFavorite(@RequestBody UserFavorite request) {
        // İş mantığını servise paslıyoruz
        favoriteService.addUserFavorite(request);
        return ResponseEntity.ok("Favori başarıyla eklendi ve bildirimler aktif edildi.");
    }

    @DeleteMapping("/remove")
    public ResponseEntity<String> removeFavorite(@RequestParam String userId, @RequestParam Integer teamId) {
        favoriteService.deleteUserFavorite(userId, teamId);
        return ResponseEntity.ok("Favori kaldırıldı.");
    }
}