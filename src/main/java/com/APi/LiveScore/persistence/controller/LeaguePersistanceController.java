package com.APi.LiveScore.persistence.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.APi.LiveScore.persistence.entity.UserConfig;
import com.APi.LiveScore.persistence.service.LegueSyncService;

@RestController
@RequestMapping("/league/persistance")
@CrossOrigin(origins = "*")
public class LeaguePersistanceController {
	@Autowired
	private LegueSyncService service;

	@PostMapping("/add")
	public void getAllFavorites() {
		service.addAllLeague();
	}

}
