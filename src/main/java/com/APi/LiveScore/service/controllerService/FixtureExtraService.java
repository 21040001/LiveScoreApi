package com.APi.LiveScore.service.controllerService;

import java.net.URI;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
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
 * Maç detayı için API-Football'dan ek bilgiler:
 *  - /predictions        → kazanma olasılıkları, form, karşılaştırma
 *  - /fixtures/players   → her oyuncunun maçtaki puanı, dakikası, golü, asisti, kartı (takım ve forma no ile)
 */
@Service
public class FixtureExtraService {

	private static final ParameterizedTypeReference<JsonNode> JSON = new ParameterizedTypeReference<JsonNode>() {
	};
	private static final long LIVE_TTL_MS = 60_000; // canlı maçta oyuncu puanları 1 dk'da bir tazelenir
	private static final long DONE_TTL_MS = 6 * 3600_000L;
	private static final int MAX_ENTRIES = 40; // bellek için küçük tutulur

	@Autowired
	private BaseApiService api;

	/** Kısa süreli, küçük önbellek (canlı maçlar için Caffeine'deki 30 dk çok uzun) */
	private final Map<String, Object[]> playerCache = new ConcurrentHashMap<>();

	private JsonNode response(Function<UriBuilder, URI> uri) {
		try {
			JsonNode root = api.get(uri, JSON).block(Duration.ofSeconds(20));
			JsonNode r = root == null ? null : root.path("response");
			return r != null && r.isArray() ? r : JsonNodeFactory.instance.arrayNode();
		} catch (Exception e) {
			System.err.println("FixtureExtraService API error: " + e.getMessage());
			return JsonNodeFactory.instance.arrayNode();
		}
	}

	private static String text(JsonNode n) {
		return n == null || n.isNull() || n.isMissingNode() ? null : n.asText();
	}

	private static Integer integer(JsonNode n) {
		return n == null || n.isNull() || n.isMissingNode() ? null : n.asInt();
	}

	/** "45%" → 45 */
	private static Integer percent(JsonNode n) {
		String s = text(n);
		if (s == null) return null;
		try {
			return (int) Math.round(Double.parseDouble(s.replace("%", "").trim()));
		} catch (NumberFormatException e) {
			return null;
		}
	}

	/* ========================= Tahmin ========================= */

	/**
	 * {percent:{home,draw,away}, advice, winner:{id,name,comment}, underOver, goals:{home,away},
	 *  form:{home,away}, last5:{home:{form,att,def,goalsFor,goalsAgainst}, away:{...}},
	 *  comparison:[{key, home, away}]}
	 * Tahmin yoksa boş nesne döner.
	 */
	@Cacheable(value = "fixturePrediction", key = "#fixtureId")
	public Map<String, Object> getPrediction(String fixtureId) {
		Map<String, Object> out = new LinkedHashMap<>();
		JsonNode r = response(u -> u.path("/predictions").queryParam("fixture", fixtureId).build()).path(0);
		if (r.isMissingNode()) return out;

		JsonNode p = r.path("predictions");
		Map<String, Object> pct = new LinkedHashMap<>();
		pct.put("home", percent(p.path("percent").path("home")));
		pct.put("draw", percent(p.path("percent").path("draw")));
		pct.put("away", percent(p.path("percent").path("away")));
		out.put("percent", pct);
		out.put("advice", text(p.path("advice")));
		Map<String, Object> winner = new LinkedHashMap<>();
		winner.put("id", integer(p.path("winner").path("id")));
		winner.put("name", text(p.path("winner").path("name")));
		winner.put("comment", text(p.path("winner").path("comment")));
		out.put("winner", winner);
		out.put("underOver", text(p.path("under_over")));

		Map<String, Object> form = new LinkedHashMap<>();
		Map<String, Object> last5 = new LinkedHashMap<>();
		for (String side : new String[] { "home", "away" }) {
			JsonNode t = r.path("teams").path(side);
			form.put(side, text(t.path("league").path("form")));
			Map<String, Object> l = new LinkedHashMap<>();
			l.put("form", percent(t.path("last_5").path("form")));
			l.put("att", percent(t.path("last_5").path("att")));
			l.put("def", percent(t.path("last_5").path("def")));
			l.put("goalsFor", integer(t.path("last_5").path("goals").path("for").path("total")));
			l.put("goalsAgainst", integer(t.path("last_5").path("goals").path("against").path("total")));
			last5.put(side, l);
		}
		out.put("form", form);
		out.put("last5", last5);

		List<Map<String, Object>> comparison = new ArrayList<>();
		Iterator<String> keys = r.path("comparison").fieldNames();
		while (keys.hasNext()) {
			String k = keys.next();
			Map<String, Object> c = new LinkedHashMap<>();
			c.put("key", k);
			c.put("home", percent(r.path("comparison").path(k).path("home")));
			c.put("away", percent(r.path("comparison").path(k).path("away")));
			comparison.add(c);
		}
		out.put("comparison", comparison);
		return out;
	}

	/* ========================= Oyuncu istatistikleri ========================= */

	/**
	 * [{id, name, photo, teamId, number, position, rating, minutes, captain, substitute,
	 *   goals, assists, saves, conceded, yellow, red, shots, shotsOn, keyPasses, passes, passAcc}]
	 */
	public List<Map<String, Object>> getPlayerStats(String fixtureId, boolean finished) {
		Object[] cached = playerCache.get(fixtureId);
		long ttl = finished ? DONE_TTL_MS : LIVE_TTL_MS;
		if (cached != null && System.currentTimeMillis() - (Long) cached[0] < ttl) {
			@SuppressWarnings("unchecked")
			List<Map<String, Object>> list = (List<Map<String, Object>>) cached[1];
			return list;
		}

		List<Map<String, Object>> out = new ArrayList<>();
		for (JsonNode team : response(u -> u.path("/fixtures/players").queryParam("fixture", fixtureId).build())) {
			Integer teamId = integer(team.path("team").path("id"));
			for (JsonNode pl : team.path("players")) {
				JsonNode s = pl.path("statistics").path(0);
				Map<String, Object> m = new LinkedHashMap<>();
				m.put("id", integer(pl.path("player").path("id")));
				m.put("name", text(pl.path("player").path("name")));
				m.put("photo", text(pl.path("player").path("photo")));
				m.put("teamId", teamId);
				m.put("number", integer(s.path("games").path("number")));
				m.put("position", text(s.path("games").path("position")));
				m.put("rating", text(s.path("games").path("rating")));
				m.put("minutes", integer(s.path("games").path("minutes")));
				m.put("captain", s.path("games").path("captain").asBoolean(false));
				m.put("substitute", s.path("games").path("substitute").asBoolean(false));
				m.put("goals", integer(s.path("goals").path("total")));
				m.put("assists", integer(s.path("goals").path("assists")));
				m.put("saves", integer(s.path("goals").path("saves")));
				m.put("conceded", integer(s.path("goals").path("conceded")));
				m.put("yellow", integer(s.path("cards").path("yellow")));
				m.put("red", integer(s.path("cards").path("red")));
				m.put("shots", integer(s.path("shots").path("total")));
				m.put("shotsOn", integer(s.path("shots").path("on")));
				m.put("keyPasses", integer(s.path("passes").path("key")));
				m.put("passes", integer(s.path("passes").path("total")));
				m.put("passAcc", text(s.path("passes").path("accuracy")));
				out.add(m);
			}
		}

		if (!out.isEmpty()) {
			if (playerCache.size() >= MAX_ENTRIES) {
				// En eski kaydı at
				String oldest = null;
				long t = Long.MAX_VALUE;
				for (Map.Entry<String, Object[]> e : playerCache.entrySet()) {
					if ((Long) e.getValue()[0] < t) {
						t = (Long) e.getValue()[0];
						oldest = e.getKey();
					}
				}
				if (oldest != null) playerCache.remove(oldest);
			}
			playerCache.put(fixtureId, new Object[] { System.currentTimeMillis(), out });
		}
		return out;
	}
}
