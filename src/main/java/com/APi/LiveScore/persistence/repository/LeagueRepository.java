package com.APi.LiveScore.persistence.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.APi.LiveScore.persistence.entity.LeagueList;
import com.APi.LiveScore.persistence.entity.PlayerList;

@Repository
public interface LeagueRepository extends JpaRepository<LeagueList, Long>  {
	Page<LeagueList> findByNameContainingIgnoreCase(String name, Pageable pageable);
}
