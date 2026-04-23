package com.APi.LiveScore.persistence.repository;

import com.APi.LiveScore.persistence.entity.TeamList;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable; // Doğru paket
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TeamRepository extends JpaRepository<TeamList, Long> {
    
    // Standart arama (Sayfalamalı)
    Page<TeamList> findByNameContainingIgnoreCase(String name, Pageable pageable);
  ;
    // Eğer Full-Text Search kurarsan (MSSQL CONTAINS için Native Query):
    // @Query(value = "SELECT * FROM teams WHERE CONTAINS(name, :searchTerm)", nativeQuery = true)
    // List<TeamList> searchByFullText(String searchTerm);
}