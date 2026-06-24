package com.APi.LiveScore.utils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.APi.LiveScore.dto.FixturesListByDate;
import com.APi.LiveScore.dto.SectionFixtureListDto;
import com.APi.LiveScore.model.league.League;
import com.APi.LiveScore.model.league.Leagues;
import com.APi.LiveScore.service.controllerService.FixtureService;

@Service
public class SectionGroupedUtil {

    @Autowired
    private FixtureService service;

    // Önemli ligleri "Ülke:Lig İsmi" formatında tanımlıyoruz
    private static final List<String> TOP_LEAGUES = List.of(
    	"World:World Cup",	
        "England:Premier League",
        "Spain:La Liga",
        "Germany:Bundesliga",
        "Italy:Serie A",
        "France:Ligue 1",
        "Turkey:Süper Lig",
        "World:UEFA Champions League",
        "World:UEFA Europa League",
        "Netherlands:Eredivisie",
        "Portugal:Primeira Liga"
    );

    public List<SectionFixtureListDto> getGroupedMatches(String date, String timezone, int page, int size) {
        List<FixturesListByDate> allMatches = service.getFixturesByDate(date, timezone);
        
        List<SectionFixtureListDto> allSections = allMatches.stream()
                .collect(Collectors.groupingBy(m -> m.getCountry() + "-" + m.getLeague()))
                .entrySet().stream().map(entry -> {
                    FixturesListByDate firstMatch = entry.getValue().get(0);
                    return new SectionFixtureListDto(
                        firstMatch.getLeague(),
                        firstMatch.getCountry(),
                        firstMatch.getFlag(),
                        entry.getValue()
                    );
                })
                .sorted((s1, s2) -> {
                    // Ülke ve Lig adını birleştirip kontrol ediyoruz
                    String key1 = s1.getCountry() + ":" + s1.getTitle();
                    String key2 = s2.getCountry() + ":" + s2.getTitle();
                    
                    int p1 = getPriority(key1);
                    int p2 = getPriority(key2);
                    
                    if (p1 != p2) {
                        return Integer.compare(p1, p2); 
                    }
                    // Eğer ikisi de listede yoksa, önce Ülkeye sonra Lige göre alfabetik sırala
                    int countryCompare = s1.getCountry().compareTo(s2.getCountry());
                    return (countryCompare != 0) ? countryCompare : s1.getTitle().compareTo(s2.getTitle());
                })
                .collect(Collectors.toList());

        // Paging...
        int start = page * size;
        if (start >= allSections.size() || start < 0) return Collections.emptyList();
        int end = Math.min((page + 1) * size, allSections.size());

        return allSections.subList(start, end);
    }

    public List<FixturesListByDate> getGroupedMatchesByLeague(String date, String timezone, String league) {
        List<FixturesListByDate> allMatches = service.getFixturesByDate(date, timezone);
        
        List<FixturesListByDate> allMatchesByLeague = new ArrayList<FixturesListByDate>();
        
        for(FixturesListByDate e : allMatches) {
        	
        	if(e.getLeague().equals(league)) {
        		allMatchesByLeague.add(e);
        	}
        	
        }

        return allMatchesByLeague;
    }
    
    private int getPriority(String compositeKey) {
        int index = TOP_LEAGUES.indexOf(compositeKey);
        return (index != -1) ? index : 999;
    }
    
    public List<SectionFixtureListDto> getGroupedMatchesByStatus(String status, String date, String timezone, int page, int size) {
        
        // 1. Statü Gruplarını Tanımla
        List<String> liveStatuses = List.of("1H", "HT", "2H", "ET", "BT", "P", "SUSP", "INT", "LIVE");
        List<String> finishedStatuses = List.of("FT", "AET", "PEN");
        
        // 2. Tüm Maçları Getir
        List<FixturesListByDate> allMatches = service.getFixturesByDate(date, timezone);
        
        // 3. Filtreleme, Gruplandırma ve Sıralama
        List<SectionFixtureListDto> allSections = allMatches.stream()
                .filter(match -> {
                    String s = match.getStatu().toUpperCase();
                    if ("live".equalsIgnoreCase(status)) {
                        return liveStatuses.contains(s);
                    } else if ("finished".equalsIgnoreCase(status)) {
                        return finishedStatuses.contains(s);
                    } else {
                        // "upcoming" durumu: Ne canlı ne de bitmiş olanlar
                        return !liveStatuses.contains(s) && !finishedStatuses.contains(s);
                    }
                })
                .collect(Collectors.groupingBy(m -> m.getCountry() + "-" + m.getLeague()))
                .entrySet().stream().map(entry -> {
                    FixturesListByDate firstMatch = entry.getValue().get(0);
                    return new SectionFixtureListDto(
                        firstMatch.getLeague(),
                        firstMatch.getCountry(),
                        firstMatch.getFlag(),
                        entry.getValue()
                    );
                })
                .sorted((s1, s2) -> {
                    String key1 = s1.getCountry() + ":" + s1.getTitle();
                    String key2 = s2.getCountry() + ":" + s2.getTitle();

                    int p1 = getPriority(key1);
                    int p2 = getPriority(key2);

                    if (p1 != p2) {
                        return Integer.compare(p1, p2);
                    }
                    int countryCompare = s1.getCountry().compareTo(s2.getCountry());
                    return (countryCompare != 0) ? countryCompare : s1.getTitle().compareTo(s2.getTitle());
                })
                .collect(Collectors.toList());

        // 4. Paging (Sayfalama) Uygula
        int start = page * size;
        if (start >= allSections.size() || start < 0) {
            return Collections.emptyList();
        }
        int end = Math.min((page + 1) * size, allSections.size());

        return allSections.subList(start, end);
    }
    
    public static List<League> getLeaguesByTeam(List<Leagues> leagues) {
    	List<League> filteredLeagues = new ArrayList<League>();
    	
    	leagues.forEach(league -> {
    		filteredLeagues.add(league.getLeague());
    	});
    	
        return filteredLeagues;
    }
    
    public static List<League> getActiveLeaguesByTeamAndSeason(List<Leagues> leagues) {
        return leagues.stream()
            .filter(leagueWrapper -> leagueWrapper.getSeasons().stream()
                .anyMatch(season -> season.isCurrent())) // Sadece current: true olan sezonu içeren ligleri al
            .map(Leagues::getLeague) // Leagues objesinden League (id, name, logo) objesine geçiş yap
            .collect(Collectors.toList());
    }
    
}