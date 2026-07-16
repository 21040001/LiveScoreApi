package com.APi.LiveScore.persistence.repository;

import com.APi.LiveScore.persistence.entity.Favorites;

// Paket ismini servis olarak güncelleyebilirsin

import com.APi.LiveScore.persistence.entity.PlayerJson;
import com.APi.LiveScore.persistence.entity.TeamJson;
import com.APi.LiveScore.persistence.entity.UserConfig;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class UserStorageService {

	@Autowired
	private UserRepository userRepository;
	@Autowired
	private TeamJsonRepository teamRepository;

	// 1. TÜM KULLANICILARI VERİTABANINDAN ALMA
	public List<UserConfig> getUserWrapper() {
		return userRepository.findAll();
	}

	// 2. KULLANICI KAYDETME VEYA GÜNCELLEME
	@Transactional
	public void saveOrUpdateUser(UserConfig request) {
		// ÖNEMLİ: Gelen request null mı veya deviceId boş mu kontrol et
		if (request == null || request.getDeviceId() == null) {
			throw new IllegalArgumentException("Cihaz ID boş olamaz!");
		}

		// findById'ye null gitmesini bu kontrolle engelleriz
		UserConfig user = userRepository.findById(request.getDeviceId()).orElseGet(() -> {
			// Eğer kullanıcı yoksa yeni oluştur
			UserConfig newUser = new UserConfig();
			newUser.setDeviceId(request.getDeviceId());
			return newUser;
		});

		user.setDeviceToken(request.getDeviceToken());
		// Diğer atamalar (favorites, settings vb.)
		userRepository.save(user);
	}

	@Transactional
	@CacheEvict(value = "tokensByFavoriteTeam", key = "#newTeam.id", cacheManager = "repoCacheManager")
	public void addTeamToFavorites(String deviceId, TeamJson newTeam) {
	    userRepository.findById(deviceId).ifPresent(user -> {
	        // 1. Favori objesi ve listesi yoksa oluştur (Önceki adımlarda yapmıştık)
	        if (user.getFavorites() == null) {
	            user.setFavorites(new Favorites());
	        }
	        if (user.getFavorites().getTeams() == null) {
	            user.getFavorites().setTeams(new ArrayList<>());
	        }

	        // 2. KRİTİK NOKTA: Takım DB'de var mı? Yoksa kaydet!
	        TeamJson managedTeam = teamRepository.findById(newTeam.getId())
	            .orElseGet(() -> {
	                // Eğer DB'de yoksa, React Native'den gelen bilgilerle yeni bir kayıt aç
	                System.out.println("Takım DB'de yoktu, yeni kayıt oluşturuluyor: " + newTeam.getName());
	                return teamRepository.save(newTeam); 
	            });

	        // 3. Artık güvenle listeye ekle
	        boolean alreadyFavorited = user.getFavorites().getTeams().stream()
	                .anyMatch(t -> t.getId().equals(managedTeam.getId()));

	        if (!alreadyFavorited) {
	            user.getFavorites().getTeams().add(managedTeam);
	            userRepository.save(user);
	        }
	    });
	}

	@Transactional
	@CacheEvict(value = "tokensByFavoritePlayer", key = "#newPlayer.id", cacheManager = "repoCacheManager")
	public void addPlayerToFavorites(String deviceId, PlayerJson newPlayer) {
	    userRepository.findById(deviceId).ifPresent(user -> {
	        if (user.getFavorites() == null) {
	            user.setFavorites(new Favorites());
	        }
	        
	        // Oyuncu listesi null mı kontrolü
	        if (user.getFavorites().getPlayers() == null) {
	            user.getFavorites().setPlayers(new ArrayList<>());
	        }

	        boolean alreadyFavorited = user.getFavorites().getPlayers().stream()
	                .anyMatch(p -> p.getId().equals(newPlayer.getId()));

	        if (!alreadyFavorited) {
	            user.getFavorites().getPlayers().add(newPlayer);
	            userRepository.save(user);
	        }
	    });
	}

	// 5. OYUNCU TAKİPÇİ TOKENLARINI ÇEKME
	@Cacheable(value = "tokensByFavoritePlayer", key = "#playerId", cacheManager = "repoCacheManager")
	public List<String> getTokensByFavoritePlayer(int playerId) {
	    System.out.println("DB Sorgusu: Player ID " + playerId + " için tokenlar çekiliyor...");
	    return userRepository.findTokensByFavoritePlayer(playerId);
	}

	// 6. TAKIM TAKİPÇİ TOKENLARINI ÇEKME
	@Cacheable(value = "tokensByFavoriteTeam", key = "#teamId", cacheManager = "repoCacheManager")
	public List<String> getTokensByFavoriteTeam(int teamId) {
	    System.out.println("DB Sorgusu: Team ID " + teamId + " için tokenlar çekiliyor...");
	    return userRepository.findTokensByFavoriteTeam(teamId);
	}
}