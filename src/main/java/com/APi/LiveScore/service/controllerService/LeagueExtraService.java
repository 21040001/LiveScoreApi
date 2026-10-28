package com.APi.LiveScore.service.controllerService;

import java.net.URI;
import java.time.Duration;
import java.util.ArrayList;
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
 * Lig sayfası oyuncu sıralamaları (API-Football):
 *  goals   → /players/topscorers
 *  assists → /players/topassists
 *  yellow  → /players/topyellowcards
 *  red     → /players/topredcards
 *
 * Bellek dostu: API'nin büyük yanıtı yerine her oyuncu için sadece gereken birkaç alan saklanır.
 */
@Service
public class LeagueExtraService {

	private static final ParameterizedTypeReference<JsonNode> JSON = new ParameterizedTypeReference<JsonNode>() {
	};
	private static final int LIMIT = 20;

	@Autowired
	private BaseApiService api;

	private JsonNode response(Function<UriBuilder, URI> uri) {
		try {
			JsonNode root = api.get(uri, JSON).block(Duration.ofSeconds(20));
			JsonNode r = root == null ? null : root.path("response");
			return r != null && r.isArray() ? r : JsonNodeFactory.instance.arrayNode();
		} catch (Exception e) {
			System.err.println("LeagueExtraService API error: " + e.getMessage());
			return JsonNodeFactory.instance.arrayNode();
		}
	}

	private static String text(JsonNode n) {
		return n == null || n.isNull() || n.isMissingNode() ? null : n.asText();
	}

	private static int num(JsonNode n) {
		return n == null || n.isNull() || n.isMissingNode() ? 0 : n.asInt();
	}

	private static String path(String type) {
		switch (type == null ? "goals" : type) {
		case "assists":
			return "/players/topassists";
		case "yellow":
			return "/players/topyellowcards";
		case "red":
			return "/players/topredcards";
		default:
			return "/players/topscorers";
		}
	}

	/**
	 * [{id, name, photo, nationality, team:{id,name,logo}, apps, minutes, goals, assists, penalty, yellow, red, rating}]
	 */
	@Cacheable(value = "leagueTopPlayers", key = "#league + '|' + #season + '|' + #type")
	public List<Map<String, Object>> getTopPlayers(String league, String season, String type) {
		List<Map<String, Object>> out = new ArrayList<>();
		String p = path(type);
		for (JsonNode item : response(u -> u.path(p).queryParam("league", league).queryParam("season", season).build())) {
			if (out.size() >= LIMIT) break;
			JsonNode pl = item.path("player");
			// Oyuncu sezon içinde takım değiştirdiyse bu ligdeki kayıtları toplanır
			int apps = 0, minutes = 0, goals = 0, assists = 0, penalty = 0, yellow = 0, red = 0;
			double ratingSum = 0;
			int ratingApps = 0;
			JsonNode team = null;
			for (JsonNode s : item.path("statistics")) {
				if (!league.equals(text(s.path("league").path("id")))) continue;
				int a = num(s.path("games").path("appearences"));
				apps += a;
				minutes += num(s.path("games").path("minutes"));
				goals += num(s.path("goals").path("total"));
				assists += num(s.path("goals").path("assists"));
				penalty += num(s.path("penalty").path("scored"));
				yellow += num(s.path("cards").path("yellow")) + num(s.path("cards").path("yellowred"));
				red += num(s.path("cards").path("red"));
				String r = text(s.path("games").path("rating"));
				if (r != null && a > 0) {
					try {
						ratingSum += Double.parseDouble(r) * a;
						ratingApps += a;
					} catch (NumberFormatException ignored) {
					}
				}
				if (team == null) team = s.path("team");
			}
			Map<String, Object> t = new LinkedHashMap<>();
			if (team != null) {
				t.put("id", num(team.path("id")));
				t.put("name", text(team.path("name")));
				t.put("logo", text(team.path("logo")));
			}
			Map<String, Object> m = new LinkedHashMap<>();
			m.put("id", num(pl.path("id")));
			m.put("name", text(pl.path("name")));
			m.put("photo", text(pl.path("photo")));
			m.put("nationality", text(pl.path("nationality")));
			m.put("team", t);
			m.put("apps", apps);
			m.put("minutes", minutes);
			m.put("goals", goals);
			m.put("assists", assists);
			m.put("penalty", penalty);
			m.put("yellow", yellow);
			m.put("red", red);
			m.put("rating", ratingApps > 0 ? Math.round(ratingSum / ratingApps * 100.0) / 100.0 : null);
			out.add(m);
		}
		return out;
	}
}
