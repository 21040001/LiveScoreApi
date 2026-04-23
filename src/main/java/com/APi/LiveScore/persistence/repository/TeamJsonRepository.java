package com.APi.LiveScore.persistence.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.APi.LiveScore.persistence.entity.TeamJson;

@Repository
public interface TeamJsonRepository extends JpaRepository<TeamJson, Integer> { 
	Optional<TeamJson> findById(Integer teamId);
}
