package com.APi.LiveScore.utils;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.APi.LiveScore.dto.FixturesListByDate;
import com.APi.LiveScore.model.fixturesModel.FixtureModel;

@Service
public class CacheManagerUtils {

	private static final Logger log = LoggerFactory.getLogger(CacheManagerUtils.class);

	@Autowired
	@Qualifier("fixtureCacheManager")
	private CacheManager cacheManager;

	@Async("fixturesCached")
	public void updateFixturesCache(List<FixtureModel> currentFixtures, String date, String timezone) {
		Cache cache = cacheManager.getCache("fixturesByDate");
		if (cache == null) {
			log.error("[CACHE] 'fixturesByDate' cache bulunamadı!");
			return;
		}

		String cacheKey = date + "|" + timezone;
		Cache.ValueWrapper wrapper = cache.get(cacheKey);
		if (wrapper == null) {
			log.warn("[CACHE] fixturesByDate key='{}' için cache miss - güncelleme atlandı", cacheKey);
			return;
		}

		List<FixturesListByDate> cachedData = (List<FixturesListByDate>) wrapper.get();
		if (cachedData == null) {
			log.warn("[CACHE] fixturesByDate key='{}' null değer döndü", cacheKey);
			return;
		}

		log.info("[CACHE] fixturesByDate güncelleniyor: {} canlı maç, {} cache kaydı", currentFixtures.size(), cachedData.size());
		int updatedCount = 0;
		for (FixturesListByDate fixturesList : cachedData) {
			boolean matched = currentFixtures.stream()
					.filter(f -> f.getFixture().getId().equals(fixturesList.getId()))
					.findFirst()
					.map(liveMatch -> {
						Integer oldElapsed = fixturesList.getElapsed();
						fixturesList.setAwayScore(liveMatch.getGoals().getAway());
						fixturesList.setHomeScore(liveMatch.getGoals().getHome());
						fixturesList.setExtraTimeAwayScore(liveMatch.getScore().getExtratime().getAway());
						fixturesList.setExtraTimeHomeScore(liveMatch.getScore().getExtratime().getHome());
						fixturesList.setPenaltyAwayScore(liveMatch.getScore().getExtratime().getAway());
						fixturesList.setPenaltyHomeScore(liveMatch.getScore().getExtratime().getHome());
						fixturesList.setElapsed(liveMatch.getFixture().getStatus().getElapsed());
						fixturesList.setStatu(liveMatch.getFixture().getStatus().getShortStatus());
						log.debug("[CACHE] Maç {} elapsed güncellendi: {} -> {}", fixturesList.getId(), oldElapsed, liveMatch.getFixture().getStatus().getElapsed());
						return true;
					}).orElse(false);
			if (matched) updatedCount++;
		}
		log.info("[CACHE] fixturesByDate güncelleme tamamlandı: {}/{} maç güncellendi", updatedCount, cachedData.size());
		cache.put(cacheKey, cachedData);
	}

	@Async("taskExecutor")
	public void updateFixtureCache(FixtureModel currentFixture) {
		Cache cache = cacheManager.getCache("fixtureById");
		if (cache == null) {
			log.error("[CACHE] 'fixtureById' cache bulunamadı!");
			return;
		}

		String id = currentFixture.getFixture().getId();
		String timezone = "Europe/Istanbul";
		String cacheKey = id + "|" + timezone;

		Cache.ValueWrapper wrapper = cache.get(cacheKey);
		if (wrapper == null) {
			log.debug("[CACHE] fixtureById key='{}' cache miss - atlandı", cacheKey);
			return;
		}

		FixtureModel cachedData = (FixtureModel) wrapper.get();
		if (cachedData == null) {
			log.warn("[CACHE] fixtureById key='{}' null değer", cacheKey);
			return;
		}

		cachedData.setEvents(currentFixture.getEvents());
		cachedData.setFixture(currentFixture.getFixture());
		cachedData.setGoals(currentFixture.getGoals());
		cachedData.setScore(currentFixture.getScore());
		cache.put(cacheKey, cachedData);
		log.debug("[CACHE] fixtureById id='{}' güncellendi", id);
	}
	
	
	@Async("finishedFixtureCached")
	public void updateFinishedFixtureCache(FixtureModel finishedFixture, String date, String timezone) {
		Cache cache = cacheManager.getCache("fixturesByDate");
		if (cache == null) {
			log.error("[CACHE] 'fixturesByDate' cache bulunamadı (finished)!");
			return;
		}

		String cacheKey = date + "|" + timezone;
		Cache.ValueWrapper wrapper = cache.get(cacheKey);
		if (wrapper == null) {
			log.warn("[CACHE] fixturesByDate key='{}' finished maç için cache miss", cacheKey);
			return;
		}

		List<FixturesListByDate> cachedData = (List<FixturesListByDate>) wrapper.get();
		if (cachedData == null) return;

		String fixtureId = finishedFixture.getFixture().getId();
		boolean found = cachedData.stream()
				.filter(f -> f.getId().equals(fixtureId))
				.findFirst()
				.map(f -> { f.setStatu("FT"); return true; })
				.orElse(false);

		if (found) {
			log.info("[CACHE] Maç {} FT olarak işaretlendi", fixtureId);
			cache.put(cacheKey, cachedData);
		} else {
			log.warn("[CACHE] Biten maç {} cache'de bulunamadı", fixtureId);
		}
	}
}
