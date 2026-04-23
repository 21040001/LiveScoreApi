package com.APi.LiveScore.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.APi.LiveScore.persistence.entity.PlayerList;

@Repository
public interface PlayerRepository extends JpaRepository<PlayerList, Long> {
	// 1. Oyuncu Arama Motoru (Senin için en kritiği)
    // İsim içinde geçen kelimeye göre arama yapar (Case-insensitive)
    Page<PlayerList> findByNameContainingIgnoreCase(String name, Pageable pageable);

    // 2. Takım Sayfası İçin Oyuncuları Getirme
    // Bir takıma tıkladığında o takımdaki oyuncuları listelemek için kullanacağız
    List<PlayerList> findByTeam_TeamId(Long teamId);

    // 3. Mevki Bazlı Filtreleme (Opsiyonel)
    // Sadece kalecileri veya forvetleri listelemek istersen
    List<PlayerList> findByPosition(String position);
}