package com.APi.LiveScore.notification;

import com.APi.LiveScore.model.fixturesModel.FixtureModel;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.util.List;

@Component
public class MatchStateStore {

    // Key: fixtureId, Value: son bilinen FixtureModel
    private final Map<String, FixtureModel> previousLiveFixtures = new ConcurrentHashMap<>();

    /**
     * Yeni snapshot ile öncekini karşılaştır.
     * Önceki listede olup yeni listede OLMAYAN maçlar bitti demektir.
     */
    public List<FixtureModel> detectFinishedMatches(List<FixtureModel> currentFixtures) {
        Set<String> currentIds = currentFixtures.stream()
                .map(f -> f.getFixture().getId())
                .collect(Collectors.toSet());

        // Önceki snapshot'ta var, şimdi yok → bitti
        List<FixtureModel> finished = previousLiveFixtures.values().stream()
                .filter(f -> !currentIds.contains(f.getFixture().getId()))
                .collect(Collectors.toList());

        // Snapshot'ı güncelle
        previousLiveFixtures.clear();
        currentFixtures.forEach(f -> previousLiveFixtures.put(f.getFixture().getId(), f));

        return finished;
    }

    public boolean hasPreviousSnapshot() {
        return !previousLiveFixtures.isEmpty();
    }
}