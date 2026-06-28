package com.APi.LiveScore.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.APi.LiveScore.persistence.entity.PlayerList;

@Repository
public interface PlayerRepository extends JpaRepository<PlayerList, Long> {

    // 1. Oyuncu Arama Motoru
    Page<PlayerList> findByNameContainingIgnoreCase(String name, Pageable pageable);

    // 2. Takım Sayfası İçin Oyuncuları Getirme
    @Cacheable(value = "findByTeam_TeamId", key = "#teamId", cacheManager = "playerRepoService" )
    List<PlayerList> findByTeam_TeamId(Long teamId);

    // 3. Mevki Bazlı Filtreleme
    @Cacheable(value = "findByPosition", key = "#position", cacheManager = "playerRepoService")
    List<PlayerList> findByPosition(String position);

    // 4. ID Listesine Göre Oyuncuları Getirme (Cache Eklendi)
    @Cacheable(value = "findAllByIdIn", key = "#ids", cacheManager = "playerRepoService")
    @Query("SELECT p FROM PlayerList p WHERE p.id IN :ids")
    List<PlayerList> findAllByIdIn(@Param("ids") List<Long> ids);
}