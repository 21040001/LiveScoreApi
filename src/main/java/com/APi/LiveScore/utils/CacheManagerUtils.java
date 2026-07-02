package com.APi.LiveScore.utils;

import java.util.List;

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
	
	@Autowired
	@Qualifier("fixtureCacheManager")
	private CacheManager cacheManager;

	@Async("fixturesCached")
	public void updateFixturesCache(List<FixtureModel> currentFixtures, String date, String timezone) {
		// 1. Cache'e eriş (Senin ApiConfig'deki isimlendirmen: "fixturesByDate")
		Cache cache = cacheManager.getCache("fixturesByDate");
		if (cache == null)
			return;

		// 2. Cache anahtarını oluştur (Senin @Cacheable key yapın: #date + '|' +
		// #timezone)
		String cacheKey = date + "|" + timezone;

		// 3. Mevcut cache'lenmiş listeyi al
		Cache.ValueWrapper wrapper = cache.get(cacheKey);
		if (wrapper != null) {
			List<FixturesListByDate> cachedData = (List<FixturesListByDate>) wrapper.get();
			if (cachedData != null) {
				// 4. Cache'teki her bir maçı canlıdan gelenle güncelle
				for (FixturesListByDate fixturesList : cachedData) {
					// Canlı listeden bu maçı bul
					currentFixtures.stream().filter(f -> f.getFixture().getId().equals(fixturesList.getId()))
							.findFirst().ifPresent(liveMatch -> {
								// Sadece değişen alanları güncelle (Skor, Dakika vb.)
								fixturesList.setAwayScore(liveMatch.getGoals().getAway());
								fixturesList.setHomeScore(liveMatch.getGoals().getHome());
								fixturesList.setExtraTimeAwayScore(liveMatch.getScore().getExtratime().getAway());
								fixturesList.setExtraTimeHomeScore(liveMatch.getScore().getExtratime().getHome());
								fixturesList.setPenaltyAwayScore(liveMatch.getScore().getExtratime().getAway());
								fixturesList.setPenaltyHomeScore(liveMatch.getScore().getExtratime().getHome());
								fixturesList.setElapsed(liveMatch.getFixture().getStatus().getElapsed());
								fixturesList.setStatu(liveMatch.getFixture().getStatus().getShortStatus());
							});
				}

				// 5. Güncellenmiş listeyi tekrar cache'e yaz
				cache.put(cacheKey, cachedData);
			}
		}
	}

	@Async("taskExecutor")
	public void updateFixtureCache(FixtureModel currentFixture) {
		// 1. Cache'e eriş (Senin ApiConfig'deki isimlendirmen: "fixturesByDate")
		Cache cache = cacheManager.getCache("fixtureById");
		if (cache == null)
			return;
		
		String id = currentFixture.getFixture().getId() ;
		String timezone = "Europe/Istanbul";

		// 2. Cache anahtarını oluştur (Senin @Cacheable key yapın: #date + '|' +
		// #timezone)
		String cacheKey = id + "|" + timezone;

		// 3. Mevcut cache'lenmiş listeyi al
		Cache.ValueWrapper wrapper = cache.get(cacheKey);
		
		if (wrapper != null) {
			FixtureModel cachedData = (FixtureModel) wrapper.get();
			if (cachedData != null) {
				// 4. Cache'teki her bir maçı canlıdan gelenle güncelle
				
				cachedData.setEvents(currentFixture.getEvents());
				cachedData.setFixture(currentFixture.getFixture());
				cachedData.setGoals(currentFixture.getGoals());
				cachedData.setScore(currentFixture.getScore());

				// 5. Güncellenmiş listeyi tekrar cache'e yaz
				cache.put(cacheKey, cachedData);
			}
		}

	}
	
	
	@Async("finishedFixtureCached")
	public void updateFinishedFixtureCache(FixtureModel finishedFixture, String date, String timezone) {
	    Cache cache = cacheManager.getCache("fixturesByDate");
	    if (cache == null)
	        return;

	    String cacheKey = date + "|" + timezone;

	    Cache.ValueWrapper wrapper = cache.get(cacheKey);
	    if (wrapper != null) {
	        List<FixturesListByDate> cachedData = (List<FixturesListByDate>) wrapper.get();
	        if (cachedData != null) {

	            cachedData.stream()
	                .filter(f -> f.getId().equals(finishedFixture.getFixture().getId()))
	                .findFirst()
	                .ifPresent(fixturesList -> {
	                    fixturesList.setStatu("FT");
	                });

	            cache.put(cacheKey, cachedData);
	        }
	    }
	}
}
