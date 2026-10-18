package com.APi.LiveScore.persistence.repository;

import com.APi.LiveScore.persistence.entity.Favorites;
import com.APi.LiveScore.persistence.entity.LeagueList;
import com.APi.LiveScore.persistence.entity.PlayerJson;
import com.APi.LiveScore.persistence.entity.PlayerList;
import com.APi.LiveScore.persistence.entity.SettingJson;
import com.APi.LiveScore.persistence.entity.TeamJson;
import com.APi.LiveScore.persistence.entity.TeamList;
import com.APi.LiveScore.persistence.entity.UserConfig;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class UserStorageService {

	@Autowired
	private UserRepository userRepository;
	@Autowired
	private TeamJsonRepository teamJsonRepository;
	@Autowired
	private TeamRepository teamRepository;
	@Autowired
	private LeagueRepository leagueRepository;
	@Autowired
	private PlayerRepository playerRepository;

	public List<UserConfig> getUserWrapper() {
		return userRepository.findAll();
	}

	@Transactional
	public void saveOrUpdateUser(UserConfig request) {
		if (request == null || request.getDeviceId() == null) {
			throw new IllegalArgumentException("Cihaz ID boş olamaz!");
		}

		UserConfig user = userRepository.findById(request.getDeviceId()).orElseGet(() -> {
			UserConfig newUser = new UserConfig();
			newUser.setDeviceId(request.getDeviceId());
			return newUser;
		});

		user.setDeviceToken(request.getDeviceToken());
		userRepository.save(user);
	}

	@Transactional(readOnly = true)
	public List<TeamList> getAllFavoriTeamById(String deviceId) {
		// 1. Kullanıcının favori takım ID'lerini topla (Long tipine dönüştürerek)
		List<Long> favoriteTeamIds = userRepository.findById(deviceId).map(user -> {
			if (user.getFavorites() == null || user.getFavorites().getTeams() == null
					|| user.getFavorites().getTeams().isEmpty()) {
				return Collections.<Long>emptyList();
			}

			// TeamJson içindeki id Integer ise Long'a map ediyoruz
			return user.getFavorites().getTeams().stream().map(team -> team.getId().longValue()).toList();
		}).orElse(Collections.emptyList());

		// 2. Eğer favori yoksa boş liste dön
		if (favoriteTeamIds.isEmpty()) {
			return Collections.emptyList();
		}

		// 3. Sadece favori ID'lere karşılık gelen TeamList kayıtlarını DB'den getir
		return teamRepository.findAllById(favoriteTeamIds);
	}

	@Transactional(readOnly = true)
	public List<PlayerList> getAllFavoriPlayerById(String deviceId) {
		// 1. Kullanıcının favori takım ID'lerini topla (Long tipine dönüştürerek)
		List<Long> favoritePlayerIds = userRepository.findById(deviceId).map(user -> {
			if (user.getFavorites() == null || user.getFavorites().getPlayers() == null
					|| user.getFavorites().getPlayers().isEmpty()) {
				return Collections.<Long>emptyList();
			}

			// TeamJson içindeki id Integer ise Long'a map ediyoruz
			return user.getFavorites().getPlayers().stream().map(team -> team.getId().longValue()).toList();
		}).orElse(Collections.emptyList());

		// 2. Eğer favori yoksa boş liste dön
		if (favoritePlayerIds.isEmpty()) {
			return Collections.emptyList();
		}

		// 3. Sadece favori ID'lere karşılık gelen TeamList kayıtlarını DB'den getir
		return playerRepository.findAllById(favoritePlayerIds);
	}

	@Transactional(readOnly = true)
	public List<LeagueList> getAllFavoriLeagueById(String deviceId) {
		// 1. Kullanıcının favori takım ID'lerini topla (Long tipine dönüştürerek)
		List<Long> favoriteLeaguesIds = userRepository.findById(deviceId).map(user -> {
			if (user.getFavorites() == null || user.getFavorites().getLeagues() == null
					|| user.getFavorites().getLeagues().isEmpty()) {
				return Collections.<Long>emptyList();
			}

			// TeamJson içindeki id Integer ise Long'a map ediyoruz
			return user.getFavorites().getLeagues().stream().map(team -> team.getId().longValue()).toList();
		}).orElse(Collections.emptyList());

		// 2. Eğer favori yoksa boş liste dön
		if (favoriteLeaguesIds.isEmpty()) {
			return Collections.emptyList();
		}

		// 3. Sadece favori ID'lere karşılık gelen TeamList kayıtlarını DB'den getir
		return leagueRepository.findAllById(favoriteLeaguesIds);
	}

	@Transactional
	@CacheEvict(value = "tokensByFavoriteTeam", allEntries = true, cacheManager = "repoCacheManager")
	public void addTeamToFavorites(String deviceId, TeamJson newTeam) {
		// DÜZELTİLDİ: Kullanıcı yoksa oluşturuluyor (orElseGet)
		UserConfig user = userRepository.findById(deviceId).orElseGet(() -> {
			UserConfig newUser = new UserConfig();
			newUser.setDeviceId(deviceId);
			return userRepository.save(newUser);
		});

		if (user.getFavorites() == null) {
			user.setFavorites(new Favorites());
		}
		if (user.getFavorites().getTeams() == null) {
			user.getFavorites().setTeams(new ArrayList<>());
		}

		TeamJson managedTeam = teamJsonRepository.findById(newTeam.getId())
				.orElseGet(() -> teamJsonRepository.save(newTeam));

		boolean alreadyFavorited = user.getFavorites().getTeams().stream()
				.anyMatch(t -> t.getId().equals(managedTeam.getId()));

		if (!alreadyFavorited) {
			user.getFavorites().getTeams().add(managedTeam);
			userRepository.save(user);
		}
	}

	@Transactional
	@CacheEvict(value = "tokensByFavoriteTeam", allEntries = true, cacheManager = "repoCacheManager")
	public void removeTeamFromFavorites(String deviceId, Integer teamId) {
		userRepository.findById(deviceId).ifPresent(user -> {
			if (user.getFavorites() != null && user.getFavorites().getTeams() != null) {
				boolean removed = user.getFavorites().getTeams().removeIf(p -> p.getId().equals(teamId));

				if (removed) {
					userRepository.save(user);
				}
			}
		});
	}

	@Transactional
	@CacheEvict(value = "tokensByFavoriteLeague", allEntries = true, cacheManager = "repoCacheManager")
	public void addLeagueToFavorites(String deviceId, LeagueList leagueList) {
		// DÜZELTİLDİ: Kullanıcı yoksa oluşturuluyor (orElseGet)
		UserConfig user = userRepository.findById(deviceId).orElseGet(() -> {
			UserConfig newUser = new UserConfig();
			newUser.setDeviceId(deviceId);
			return userRepository.save(newUser);
		});

		if (user.getFavorites() == null) {
			user.setFavorites(new Favorites());
		}
		// DÜZELTİLDİ: eskiden takım listesi kontrol ediliyordu; lig listesi null ise
		// NullPointerException oluyor, aynı ID'li bir takım favorideyse lig eklenmiyordu
		if (user.getFavorites().getLeagues() == null) {
			user.getFavorites().setLeagues(new ArrayList<>());
		}

		LeagueList managedTeam = leagueRepository.findById(leagueList.getId())
				.orElseGet(() -> leagueRepository.save(leagueList));

		boolean alreadyFavorited = user.getFavorites().getLeagues().stream()
				.anyMatch(l -> l.getId().equals(managedTeam.getId()));

		if (!alreadyFavorited) {
			user.getFavorites().getLeagues().add(managedTeam);
			userRepository.save(user);
		}
	}

	@Transactional
	@CacheEvict(value = "tokensByFavoriteLeague", allEntries = true, cacheManager = "repoCacheManager")
	public void removeLeagueFromFavorites(String deviceId, Integer leagueId) {
	    if (leagueId == null) return;

	    userRepository.findById(deviceId).ifPresent(user -> {
	        if (user.getFavorites() != null && user.getFavorites().getLeagues() != null) {
	            
	            // intValue() ile primitive seviyede sayısal kıyaslama yapıyoruz (Tip uyuşmazlığını çözer)
	            boolean removed = user.getFavorites().getLeagues()
	                    .removeIf(league -> league.getId() != null && 
	                                        league.getId().intValue() == leagueId.intValue());

	            if (removed) {
	                userRepository.save(user);
	                System.out.println("Lig favorilerden başarıyla çıkarıldı. ID: " + leagueId);
	            } else {
	                System.out.println("Çıkarılmak istenen lig favorilerde bulunamadı. ID: " + leagueId);
	            }
	        }
	    });
	}
	@Transactional
	@CacheEvict(value = "tokensByFavoritePlayer", allEntries = true, cacheManager = "repoCacheManager")
	public void addPlayerToFavorites(String deviceId, PlayerJson newPlayer) {
		UserConfig user = userRepository.findById(deviceId).orElseGet(() -> {
			UserConfig newUser = new UserConfig();
			newUser.setDeviceId(deviceId);
			return userRepository.save(newUser);
		});

		if (user.getFavorites() == null) {
			user.setFavorites(new Favorites());
		}
		if (user.getFavorites().getPlayers() == null) {
			user.getFavorites().setPlayers(new ArrayList<>());
		}

		boolean alreadyFavorited = user.getFavorites().getPlayers().stream()
				.anyMatch(p -> p.getId().equals(newPlayer.getId()));

		if (!alreadyFavorited) {
			user.getFavorites().getPlayers().add(newPlayer);
			userRepository.save(user);
		}
	}

	@Transactional
	@CacheEvict(value = "tokensByFavoritePlayer", allEntries = true, cacheManager = "repoCacheManager")
	public void removePlayerFromFavorites(String deviceId, Integer playerId) {
		userRepository.findById(deviceId).ifPresent(user -> {
			if (user.getFavorites() != null && user.getFavorites().getPlayers() != null) {
				boolean removed = user.getFavorites().getPlayers().removeIf(p -> p.getId().equals(playerId));

				if (removed) {
					userRepository.save(user);
				}
			}
		});
	}

	@Cacheable(value = "tokensByFavoritePlayer", key = "#playerId + '|' + #type", cacheManager = "repoCacheManager")
	public List<String> getTokensByFavoritePlayer(int playerId, String type) {
		return userRepository.findTokensByFavoritePlayer(playerId, type);
	}

	@Cacheable(value = "tokensByFavoriteTeam", key = "#teamId + '|' + #type", cacheManager = "repoCacheManager")
	public List<String> getTokensByFavoriteTeam(int teamId, String type) {
		return userRepository.findTokensByFavoriteTeam(teamId, type);
	}

	@Cacheable(value = "tokensByFavoriteLeague", key = "#leagueId + '|' + #type", cacheManager = "repoCacheManager")
	public List<String> getTokensByFavoriteLeague(long leagueId, String type) {
		return userRepository.findTokensByFavoriteLeague(leagueId, type);
	}

	/* ========================= BİLDİRİM AYARLARI ========================= */

	@Transactional(readOnly = true)
	public SettingJson getSettings(String deviceId) {
		return userRepository.findById(deviceId)
				.map(UserConfig::getSettings)
				.orElse(null);
	}

	@Transactional
	@Caching(evict = {
			@CacheEvict(value = "tokensByFavoriteTeam", allEntries = true, cacheManager = "repoCacheManager"),
			@CacheEvict(value = "tokensByFavoritePlayer", allEntries = true, cacheManager = "repoCacheManager"),
			@CacheEvict(value = "tokensByFavoriteLeague", allEntries = true, cacheManager = "repoCacheManager") })
	public SettingJson updateSettings(String deviceId, SettingJson incoming) {
		UserConfig user = userRepository.findById(deviceId).orElseGet(() -> {
			UserConfig newUser = new UserConfig();
			newUser.setDeviceId(deviceId);
			return newUser;
		});

		SettingJson settings = user.getSettings() != null ? user.getSettings() : new SettingJson();
		settings.setNotificationsEnabled(incoming.isNotificationsEnabled());
		if (incoming.getNotifyGoals() != null) settings.setNotifyGoals(incoming.getNotifyGoals());
		if (incoming.getNotifyMatchStatus() != null) settings.setNotifyMatchStatus(incoming.getNotifyMatchStatus());
		if (incoming.getNotifyLineups() != null) settings.setNotifyLineups(incoming.getNotifyLineups());
		if (incoming.getNotifyUpcoming() != null) settings.setNotifyUpcoming(incoming.getNotifyUpcoming());
		if (incoming.getLanguage() != null) settings.setLanguage(incoming.getLanguage());

		user.setSettings(settings);
		userRepository.save(user);
		return settings;
	}
}
