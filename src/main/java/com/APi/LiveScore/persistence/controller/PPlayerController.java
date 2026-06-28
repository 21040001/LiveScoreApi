package com.APi.LiveScore.persistence.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.APi.LiveScore.persistence.entity.PlayerList;
import com.APi.LiveScore.persistence.service.PlayerControllerService;

@RestController
@RequestMapping("/pplayer") //pp persistence player
public class PPlayerController {
	
	@Autowired
	private PlayerControllerService service;
	
	@GetMapping("/byId") // veritabanidan oyuncu alma 
    public PlayerList addFavorite(@RequestParam Long id) {
        // İş mantığını servise paslıyoruz
        return service.getPlayerById(id);
    }
	
}
