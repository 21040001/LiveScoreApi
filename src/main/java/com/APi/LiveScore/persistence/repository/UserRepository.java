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

	/*
	 * Ayar filtresi: kullanıcının ayar kaydı yoksa (eski kullanıcılar) her şey açık kabul edilir.
	 * Varsa ana anahtar açık olmalı ve istenen bildirim türü kapatılmamış olmalı.
	 */
	String SETTINGS_FILTER = " AND (s.id IS NULL OR (s.notifications_enabled = 1 AND ("
			+ " :type = 'ANY'"
			+ " OR (:type = 'GOAL' AND COALESCE(s.notify_goals, 1) = 1)"
			+ " OR (:type = 'MATCH_STATUS' AND COALESCE(s.notify_match_status, 1) = 1)"
			+ " OR (:type = 'LINEUPS' AND COALESCE(s.notify_lineups, 1) = 1)"
			+ " OR (:type = 'UPCOMING' AND COALESCE(s.notify_upcoming, 1) = 1))))";

	// Takımı favoriye ekleyen kullanıcıların tokenları
	@Query(value = "SELECT DISTINCT u.device_token FROM users u"
			+ " JOIN favorites_teams ft ON u.favorites_id = ft.favorites_id"
			+ " LEFT JOIN user_settings s ON u.settings_id = s.id"
			+ " WHERE ft.teams_id = :teamId AND u.device_token IS NOT NULL"
			+ SETTINGS_FILTER, nativeQuery = true)
	List<String> findTokensByFavoriteTeam(@Param("teamId") int teamId, @Param("type") String type);

	// Oyuncuyu favoriye ekleyen kullanıcıların tokenları
	// (Eskiden ayar kaydı olmayan kullanıcılar hiç bildirim alamıyordu: INNER JOIN düzeltildi)
	@Query(value = "SELECT DISTINCT u.device_token FROM users u"
			+ " JOIN favorites_players fp ON u.favorites_id = fp.favorites_id"
			+ " LEFT JOIN user_settings s ON u.settings_id = s.id"
			+ " WHERE fp.players_id = :playerId AND u.device_token IS NOT NULL"
			+ SETTINGS_FILTER, nativeQuery = true)
	List<String> findTokensByFavoritePlayer(@Param("playerId") int playerId, @Param("type") String type);

	// Ligi favoriye ekleyen kullanıcıların tokenları
	@Query(value = "SELECT DISTINCT u.device_token FROM users u"
			+ " JOIN favorites_leagues fl ON u.favorites_id = fl.favorites_id"
			+ " LEFT JOIN user_settings s ON u.settings_id = s.id"
			+ " WHERE fl.league_id = :leagueId AND u.device_token IS NOT NULL"
			+ SETTINGS_FILTER, nativeQuery = true)
	List<String> findTokensByFavoriteLeague(@Param("leagueId") long leagueId, @Param("type") String type);
}
