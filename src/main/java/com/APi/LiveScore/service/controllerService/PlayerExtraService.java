package com.APi.LiveScore.service.controllerService;

import java.net.URI;
import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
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

import reactor.core.publisher.Flux;

/**
 * Oyuncu sayfası için API-Football'dan ek bilgiler:
 *  - /trophies          → kupalar
 *  - /sidelined         → sakatlık / ceza geçmişi (bitiş tarihi yoksa hâlâ sahalardan uzak)
 *  - /players/teams     → oynadığı kulüpler ve sezonlar
 *  - /fixtures + /fixtures/players → son maçlardaki puanı, dakikası, golü, asisti
 *
 * Yanıtlar JsonNode ile okunur; uygulamaya sadece gereken alanlar sade bir yapıda döner.
 */
@Service
public class PlayerExtraService {

	private static final ParameterizedTypeReference<JsonNode> JSON = new ParameterizedTypeReference<JsonNode>() {
	};
	private static final Duration TIMEOUT = Duration.ofSeconds(20);

	@Autowired
	private BaseApiService api;

	/* ========================= Yardımcılar ========================= */

	/** API yanıtındaki "response" dizisini döner; hata olursa boş dizi */
	private JsonNode response(Function<UriBuilder, URI> uri) {
		try {
			JsonNode root = api.get(uri, JSON).block(TIMEOUT);
			JsonNode r = root == null ? null : root.path("response");
			return r != null && r.isArray() ? r : JsonNodeFactory.instance.arrayNode();
		} catch (Exception e) {
			System.err.println("PlayerExtraService API error: " + e.getMessage());
			return JsonNodeFactory.instance.arrayNode();
		}
	}

	private static String text(JsonNode n) {
		return n == null || n.isNull() || n.isMissingNode() ? null : n.asText();
	}

	private static Integer integer(JsonNode n) {
		return n == null || n.isNull() || n.isMissingNode() ? null : n.asInt();
	}

	private static Map<String, Object> team(JsonNode t) {
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("id", integer(t.path("id")));
		m.put("name", text(t.path("name")));
		m.put("logo", text(t.path("logo")));
		return m;
	}

	/* ========================= Kupalar ========================= */

	@Cacheable(value = "playerTrophies", key = "#id")
	public List<Map<String, Object>> getTrophies(String id) {
		List<Map<String, Object>> out = new ArrayList<>();
		for (JsonNode t : response(u -> u.path("/trophies").queryParam("player", id).build())) {
			Map<String, Object> m = new LinkedHashMap<>();
			m.put("league", text(t.path("league")));
			m.put("country", text(t.path("country")));
			m.put("season", text(t.path("season")));
			m.put("place", text(t.path("place")));
			out.add(m);
		}
		// En yeni sezon önce ("2022/2023" ve "2022" biçimleri metin olarak doğru sıralanır)
		out.sort(Comparator.comparing((Map<String, Object> m) -> String.valueOf(m.get("season"))).reversed());
		return out;
	}

	/* ========================= Sakatlık / ceza geçmişi ========================= */

	@Cacheable(value = "playerSidelined", key = "#id")
	public List<Map<String, Object>> getSidelined(String id) {
		List<Map<String, Object>> out = new ArrayList<>();
		for (JsonNode s : response(u -> u.path("/sidelined").queryParam("player", id).build())) {
			Map<String, Object> m = new LinkedHashMap<>();
			m.put("type", text(s.path("type")));
			m.put("start", text(s.path("start")));
			m.put("end", text(s.path("end")));
			out.add(m);
		}
		out.sort(Comparator.comparing((Map<String, Object> m) -> String.valueOf(m.get("start"))).reversed());
		return out;
	}

	/* ========================= Kulüp kariyeri ========================= */

	@Cacheable(value = "playerTeams", key = "#id")
	public List<Map<String, Object>> getTeams(String id) {
		List<Map<String, Object>> out = new ArrayList<>();
		for (JsonNode t : response(u -> u.path("/players/teams").queryParam("player", id).build())) {
			List<Integer> seasons = new ArrayList<>();
			t.path("seasons").forEach(s -> seasons.add(s.asInt()));
			seasons.sort(Comparator.reverseOrder());
			Map<String, Object> m = new LinkedHashMap<>();
			m.put("team", team(t.path("team")));
			m.put("seasons", seasons);
			out.add(m);
		}
		// En son oynadığı kulüp önce
		out.sort(Comparator.comparing((Map<String, Object> m) -> {
			@SuppressWarnings("unchecked")
			List<Integer> s = (List<Integer>) m.get("seasons");
			return s.isEmpty() ? 0 : s.get(0);
		}).reversed());
		return out;
	}

	/* ========================= Son maçlar ========================= */

	/**
	 * Oyuncunun takımının son biten maçları ve oyuncunun o maçlardaki performansı.
	 * Oyuncu kadroda yoksa "played": false döner (sakat, cezalı, kadro dışı).
	 */
	@Cacheable(value = "playerRecent", key = "#id + '|' + #teamId + '|' + #last")
	public List<Map<String, Object>> getRecentMatches(String id, String teamId, int last) {
		int count = Math.max(1, Math.min(last, 10));
		// Ertelenen/iptal maçlar ayıklanacağı için biraz fazla iste
		JsonNode fixtures = response(u -> u.path("/fixtures").queryParam("team", teamId)
				.queryParam("last", count + 3).build());

		List<JsonNode> finished = new ArrayList<>();
		for (JsonNode f : fixtures) {
			String st = text(f.path("fixture").path("status").path("short"));
			if ("FT".equals(st) || "AET".equals(st) || "PEN".equals(st)) finished.add(f);
		}
		finished.sort(Comparator.comparing((JsonNode f) -> f.path("fixture").path("timestamp").asLong()).reversed());
		List<JsonNode> picked = finished.subList(0, Math.min(count, finished.size()));

		// Maç başına oyuncu istatistiği (paralel, en fazla 5 istek aynı anda)
		List<Map<String, Object>> result = Flux.fromIterable(picked)
				.flatMapSequential(f -> reactor.core.publisher.Mono
						.fromCallable(() -> buildRecent(f, id, teamId))
						.subscribeOn(reactor.core.scheduler.Schedulers.boundedElastic()), 5)
				.collectList()
				.block(Duration.ofSeconds(40));
		return result == null ? new ArrayList<>() : result;
	}

	private Map<String, Object> buildRecent(JsonNode f, String playerId, String teamId) {
		String fixtureId = text(f.path("fixture").path("id"));
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("fixtureId", fixtureId);
		m.put("date", text(f.path("fixture").path("date")));
		m.put("status", text(f.path("fixture").path("status").path("short")));
		m.put("leagueId", integer(f.path("league").path("id")));
		m.put("league", text(f.path("league").path("name")));
		m.put("leagueLogo", text(f.path("league").path("logo")));
		m.put("home", team(f.path("teams").path("home")));
		m.put("away", team(f.path("teams").path("away")));
		m.put("homeGoals", integer(f.path("goals").path("home")));
		m.put("awayGoals", integer(f.path("goals").path("away")));
		m.put("isHome", teamId.equals(text(f.path("teams").path("home").path("id"))));
		m.put("played", false);

		JsonNode teams = response(u -> u.path("/fixtures/players").queryParam("fixture", fixtureId)
				.queryParam("team", teamId).build());
		for (JsonNode t : teams) {
			for (JsonNode p : t.path("players")) {
				if (!playerId.equals(text(p.path("player").path("id")))) continue;
				JsonNode s = p.path("statistics").path(0);
				Integer minutes = integer(s.path("games").path("minutes"));
				m.put("played", minutes != null && minutes > 0);
				m.put("minutes", minutes);
				m.put("rating", text(s.path("games").path("rating")));
				m.put("substitute", s.path("games").path("substitute").asBoolean(false));
				m.put("goals", integer(s.path("goals").path("total")));
				m.put("assists", integer(s.path("goals").path("assists")));
				m.put("saves", integer(s.path("goals").path("saves")));
				m.put("conceded", integer(s.path("goals").path("conceded")));
				m.put("yellow", integer(s.path("cards").path("yellow")));
				m.put("red", integer(s.path("cards").path("red")));
				return m;
			}
		}
		return m;
	}

	/** Bitiş tarihi yok ya da gelecekteyse oyuncu hâlâ sahalardan uzak */
	public static boolean isActive(Map<String, Object> sidelined) {
		Object end = sidelined.get("end");
		if (end == null) return true;
		try {
			return !LocalDate.parse(String.valueOf(end)).isBefore(LocalDate.now());
		} catch (Exception e) {
			return false;
		}
	}
}
