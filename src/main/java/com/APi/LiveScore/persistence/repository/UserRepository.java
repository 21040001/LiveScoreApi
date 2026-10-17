package com.APi.LiveScore.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.APi.LiveScore.persistence.entity.UserConfig;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<UserConfig, String> {

	Optional<UserConfig> findByDeviceToken(String deviceToken);

	// Takımı favoriye ekleyen ve bildirimi açık olan kullanıcıların tokenları
	@Query(value = "SELECT DISTINCT u.device_token " + "FROM users u "
			+ "JOIN favorites_teams ft ON u.favorites_id = ft.favorites_id " + "WHERE ft.teams_id = :teamId "
			+ "AND u.device_token IS NOT NULL", nativeQuery = true)
	List<String> findTokensByFavoriteTeam(@Param("teamId") int teamId);

	// Oyuncuyu favoriye ekleyen ve bildirimi açık olan kullanıcıların tokenları
	@Query("SELECT u.deviceToken FROM UserConfig u " + "JOIN u.settings s " + "JOIN u.favorites f "
			+ "JOIN f.players p " + "WHERE p.id = :playerId " + "AND s.notificationsEnabled = true "
			+ "AND u.deviceToken IS NOT NULL")
	List<String> findTokensByFavoritePlayer(@Param("playerId") int playerId);

	// Ligi favoriye ekleyen kullanıcıların tokenları
	@Query(value = "SELECT DISTINCT u.device_token " + "FROM users u "
			+ "JOIN favorites_leagues fl ON u.favorites_id = fl.favorites_id " + "WHERE fl.league_id = :leagueId "
			+ "AND u.device_token IS NOT NULL", nativeQuery = true)
	List<String> findTokensByFavoriteLeague(@Param("leagueId") long leagueId);
}