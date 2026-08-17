package com.APi.LiveScore.persistence.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.APi.LiveScore.model.league.Leagues;
import com.APi.LiveScore.persistence.entity.LeagueList;
import com.APi.LiveScore.persistence.repository.LeagueRepository;
import com.APi.LiveScore.service.controllerService.LeagueService;

@Service
public class LegueSyncService {

	@Autowired
	private LeagueService service;
	@Autowired
	private LeagueRepository repo;
	
	public void addAllLeague() {
		List<Leagues> leagues = service.getAllLeague();
		leagues.forEach(league -> {
			LeagueList leag = new LeagueList();
			leag.setId(league.getLeague().getId());
			leag.setLogoUrl(league.getLeague().getLogo());
			leag.setName(league.getLeague().getName());
			leag.setType(league.getLeague().getType());
			System.out.println("Eklendi "+leag.getId());
			repo.save(leag);
		});
	}
}
