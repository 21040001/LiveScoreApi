package com.APi.LiveScore.persistence.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.APi.LiveScore.model.playerAndCoach.Player;
import com.APi.LiveScore.persistence.entity.PlayerList;
import com.APi.LiveScore.persistence.entity.TeamList;
import com.APi.LiveScore.persistence.repository.PlayerRepository;
import com.APi.LiveScore.service.controllerService.PlayerService;

@Service
public class PlayerControllerService {

	@Autowired
	private PlayerRepository repo;
	@Autowired
	private PlayerService service;

	public PlayerList getPlayerById(Long id) {
		PlayerList player = repo.findById(id).orElse(null);

		if (player == null) {
			Player player_ = service.getPlayerById(id.toString());
			TeamList team = new TeamList();
			PlayerList _player = new PlayerList();
			_player.setId(id);
			_player.setName(player_.getName());
			_player.setPhotoUrl(player_.getPhoto());
			_player.setPosition(player_.getPosition());
			_player.setTeam(null);
			repo.save(_player);
			return _player;
		} else {
			return player;
		}

	}

}
