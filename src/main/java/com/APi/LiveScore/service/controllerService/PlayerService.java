package com.APi.LiveScore.service.controllerService;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;

import com.APi.LiveScore.model.playerAndCoach.Coach;
import com.APi.LiveScore.model.playerAndCoach.Player;
import com.APi.LiveScore.model.playerAndCoach.PlayerStatistics;
import com.APi.LiveScore.model.playerAndCoach.PlayerTransfersApiResponse;
import com.APi.LiveScore.service.apiService.PlayerDataService;
import org.springframework.cache.annotation.Cacheable;
import java.time.LocalDate;
import java.util.Comparator;

import reactor.core.publisher.Mono;

@Component
public class PlayerService {

	@Autowired
	private PlayerDataService data;
	
	@Cacheable(value = "player", key = "#id")
	public Player getPlayerById(String id) {
		return data.getPlayerById(id).block();
	}
	
	@Cacheable(value = "playerStatistic", key = "#id + '|' + #season")
	public List<PlayerStatistics> getPlayerStatisticksById(String id, Integer season) {
		return data.getPlayerStatisticksById(id, season).block();
	}
	
	@Cacheable(value = "taransfers", key = "#id")
	public List<PlayerTransfersApiResponse.PlayerTransfers.Transfer> getPlayerTransferssById(String id) {
		return data.getPlayerTransfers(id).block().getTransfers();
	}
	
	@Cacheable(value = "coach", key = "#teamId")
	public Coach getCoachByTeamId(String teamId) {
	    // Mono<List<Coach>> nesnesini bloklayarak List<Coach> alıyoruz
	    List<Coach> coaches = data.getCoachByTeamId(teamId).block();

	    if (coaches == null || coaches.isEmpty()) {
	        return null;
	    }

	    return coaches.stream()
	            // 1. İlgili takım için kariyerinde end == null olan aktif antrenörleri filtrele
	            .filter(coach -> coach.getCareer() != null && coach.getCareer().stream().anyMatch(c -> 
	                    c.getTeam() != null && 
	                    teamId.equals(String.valueOf(c.getTeam().getId())) && 
	                    c.getEnd() == null
	            ))
	            // 2. Başlama tarihi (start) en yeni olanı seç
	            .max(Comparator.comparing(coach -> 
	                    coach.getCareer().stream()
	                            .filter(c -> c.getTeam() != null && teamId.equals(String.valueOf(c.getTeam().getId())) && c.getEnd() == null)
	                            .map(c -> parseDate(c.getStart()))
	                            .max(LocalDate::compareTo)
	                            .orElse(LocalDate.MIN)
	            ))
	            .orElse(null);
	}

	// Null-safe tarih ayrıştırma metodu
	private LocalDate parseDate(String dateStr) {
	    if (dateStr == null || dateStr.trim().isEmpty()) {
	        return LocalDate.MIN;
	    }
	    try {
	        return LocalDate.parse(dateStr);
	    } catch (Exception e) {
	        return LocalDate.MIN;
	    }
	}
	
	@Cacheable(value = "playerSeasons", key = "#id")
	public List<Integer> getPlayerSeasonsById(String id) {
		return data.getPlayerSeasonsById(id).block();
	}
}
