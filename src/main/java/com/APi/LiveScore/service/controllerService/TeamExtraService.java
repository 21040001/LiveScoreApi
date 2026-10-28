package com.APi.LiveScore.service.controllerService;

import java.net.URI;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriBuilder;

import com.APi.LiveScore.service.apiService.BaseApiService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;

/**
 * Takım sayfası için API-Football'dan ek bilgiler:
 *  - /players?team=&season=   → kadrodaki her oyuncunun bu sezonki maç, dakika, gol, asist, puanı
 *  - /fixtures?team=&next=1 + /injuries?fixture= → sıradaki maçta olmayacak (sakat/cezalı) oyuncular
 */
@Service
public class TeamExtraService {

	private static final ParameterizedTypeReference<JsonNode> JSON = new ParameterizedTypeReference<JsonNode>() {
	};
	private static final Duration TIMEOUT = Duration.ofSeconds(20);
	private static final int MAX_PAGES = 4; // kadro + gençler genelde 2-3 sayfa (sayfa başı 20 oyuncu)

	@Autowired
	private BaseApiService api;

	/* ========================= Yardımcılar ========================= */

	private JsonNode root(Function<UriBuilder, URI> uri) {
		try {
			JsonNode r = api.get(uri, JSON).block(TIMEOUT);
			return r == null ? JsonNodeFactory.instance.objectNode() : r;
		} catch (Exception e) {
			System.err.println("TeamExtraService API error: " + e.getMessage());
			return JsonNodeFactory.instance.objectNode();
		}
	}

	private static JsonNode response(JsonNode root) {
		JsonNode r = root.path("response");
		return r.isArray() ? r : JsonNodeFactory.instance.arrayNode();
	}

	private static String text(JsonNode n) {
		return n == null || n.isNull() || n.isMissingNode() ? null : n.asText();
	}

	private static int num(JsonNode n) {
		return n == null || n.isNull() || n.isMissingNode() ? 0 : n.asInt();
	}

	private static Map<String, Object> team(JsonNode t) {
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("id", t.path("id").isMissingNode() ? null : t.path("id").asInt());
		m.put("name", text(t.path("name")));
		m.put("logo", text(t.path("logo")));
		return m;
	}

	/* ========================= Oyuncu istatistikleri ========================= */

	/**
	 * Takımdaki oyuncuların bu sezonki toplamları (sadece bu takımdaki turnuvalar sayılır).
	 * Dönen liste dakikaya göre sıralı: [{id, name, photo, age, nationality, injured, position,
	 * number, apps, lineups, minutes, goals, assists, rating, yellow, red}]
	 */
	@Cacheable(value = "teamPlayerStats", key = "#teamId + '|' + #season")
	public List<Map<String, Object>> getPlayerStats(String teamId, int season) {
		List<Map<String, Object>> out = new ArrayList<>();
		int page = 1;
		int total = 1;
		while (page <= total && page <= MAX_PAGES) {
			final int p = page;
			JsonNode r = root(u -> u.path("/players").queryParam("team", teamId).queryParam("season", season)
					.queryParam("page", p).build());
			total = Math.max(1, r.path("paging").path("total").asInt(1));
			for (JsonNode item : response(r)) {
				Map<String, Object> row = playerRow(item, teamId);
				if (row != null) out.add(row);
			}
			page++;
		}
		out.sort(Comparator.comparing((Map<String, Object> m) -> (Integer) m.get("minutes")).reversed());
		return out;
	}

	private Map<String, Object> playerRow(JsonNode item, String teamId) {
		JsonNode pl = item.path("player");
		int apps = 0, lineups = 0, minutes = 0, goals = 0, assists = 0, yellow = 0, red = 0, saves = 0, conceded = 0;
		double ratingSum = 0;
		int ratingApps = 0;
		Integer number = null;
		Map<String, Integer> positions = new HashMap<>();

		for (JsonNode s : item.path("statistics")) {
			if (!teamId.equals(text(s.path("team").path("id")))) continue;
			int a = num(s.path("games").path("appearences"));
			apps += a;
			lineups += num(s.path("games").path("lineups"));
			minutes += num(s.path("games").path("minutes"));
			goals += num(s.path("goals").path("total"));
			assists += num(s.path("goals").path("assists"));
			saves += num(s.path("goals").path("saves"));
			conceded += num(s.path("goals").path("conceded"));
			yellow += num(s.path("cards").path("yellow")) + num(s.path("cards").path("yellowred"));
			red += num(s.path("cards").path("red"));
			String pos = text(s.path("games").path("position"));
			if (pos != null) positions.merge(pos, Math.max(a, 1), Integer::sum);
			if (number == null && !s.path("games").path("number").isNull() && !s.path("games").path("number").isMissingNode()) {
				number = s.path("games").path("number").asInt();
			}
			String rating = text(s.path("games").path("rating"));
			if (rating != null && a > 0) {
				try {
					ratingSum += Double.parseDouble(rating) * a;
					ratingApps += a;
				} catch (NumberFormatException ignored) {
				}
			}
		}
		if (positions.isEmpty() && apps == 0) return null; // bu takımda hiç kaydı yok

		String position = positions.entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey)
				.orElse(null);
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("id", pl.path("id").asInt());
		m.put("name", text(pl.path("name")));
		m.put("photo", text(pl.path("photo")));
		m.put("age", pl.path("age").isNull() ? null : pl.path("age").asInt());
		m.put("nationality", text(pl.path("nationality")));
		m.put("injured", pl.path("injured").asBoolean(false));
		m.put("position", position);
		m.put("number", number);
		m.put("apps", apps);
		m.put("lineups", lineups);
		m.put("minutes", minutes);
		m.put("goals", goals);
		m.put("assists", assists);
		m.put("saves", saves);
		m.put("conceded", conceded);
		m.put("yellow", yellow);
		m.put("red", red);
		m.put("rating", ratingApps > 0 ? Math.round(ratingSum / ratingApps * 100.0) / 100.0 : null);
		return m;
	}

	/* ========================= Sıradaki maçta olmayacaklar ========================= */

	/**
	 * {fixture: {id, date, league, home, away}, players: [{id, name, photo, type, reason}]}
	 * Sıradaki maç yoksa fixture null, players boş döner.
	 */
	@Cacheable(value = "teamMissing", key = "#teamId")
	public Map<String, Object> getMissingPlayers(String teamId) {
		Map<String, Object> out = new LinkedHashMap<>();
		out.put("fixture", null);
		out.put("players", new ArrayList<>());

		JsonNode next = response(root(u -> u.path("/fixtures").queryParam("team", teamId).queryParam("next", 1).build()))
				.path(0);
		if (next.isMissingNode()) return out;

		String fixtureId = text(next.path("fixture").path("id"));
		Map<String, Object> fx = new LinkedHashMap<>();
		fx.put("id", fixtureId);
		fx.put("date", text(next.path("fixture").path("date")));
		fx.put("league", text(next.path("league").path("name")));
		fx.put("home", team(next.path("teams").path("home")));
		fx.put("away", team(next.path("teams").path("away")));
		out.put("fixture", fx);

		List<Map<String, Object>> players = new ArrayList<>();
		for (JsonNode inj : response(root(u -> u.path("/injuries").queryParam("fixture", fixtureId).build()))) {
			if (!teamId.equals(text(inj.path("team").path("id")))) continue;
			Map<String, Object> m = new LinkedHashMap<>();
			m.put("id", inj.path("player").path("id").asInt());
			m.put("name", text(inj.path("player").path("name")));
			m.put("photo", text(inj.path("player").path("photo")));
			m.put("type", text(inj.path("player").path("type"))); // "Missing Fixture" / "Questionable"
			m.put("reason", text(inj.path("player").path("reason")));
			players.add(m);
		}
		out.put("players", players);
		return out;
	}
}
