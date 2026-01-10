package com.APi.LiveScore.model.playerAndCoach;


import java.util.List;

public class PlayerTransfersApiResponse {
	private String get;
	private Parameters parameters;
	private List<String> errors;
	private int results;
	private Paging paging;
	private List<PlayerTransfers> response;

	// Getters and Setters
	public String getGet() {
		return get;
	}

	public void setGet(String get) {
		this.get = get;
	}

	public Parameters getParameters() {
		return parameters;
	}

	public void setParameters(Parameters parameters) {
		this.parameters = parameters;
	}

	public List<String> getErrors() {
		return errors;
	}

	public void setErrors(List<String> errors) {
		this.errors = errors;
	}

	public int getResults() {
		return results;
	}

	public void setResults(int results) {
		this.results = results;
	}

	public Paging getPaging() {
		return paging;
	}

	public void setPaging(Paging paging) {
		this.paging = paging;
	}

	public List<PlayerTransfers> getResponse() {
		return response;
	}

	public void setResponse(List<PlayerTransfers> response) {
		this.response = response;
	}

	// Inner classes
	public static class Parameters {
		private String player;

		public String getPlayer() {
			return player;
		}

		public void setPlayer(String player) {
			this.player = player;
		}
	}

	public static class Paging {
		private int current;
		private int total;

		public int getCurrent() {
			return current;
		}

		public void setCurrent(int current) {
			this.current = current;
		}

		public int getTotal() {
			return total;
		}

		public void setTotal(int total) {
			this.total = total;
		}
	}

public static class PlayerTransfers {
	private Player player;
	private String update;
	private List<Transfer> transfers;

	public Player getPlayer() {
		return player;
	}

	public void setPlayer(Player player) {
		this.player = player;
	}

	public String getUpdate() {
		return update;
	}

	public void setUpdate(String update) {
		this.update = update;
	}

	public List<Transfer> getTransfers() {
		return transfers;
	}

	public void setTransfers(List<Transfer> transfers) {
		this.transfers = transfers;
	}

	public static class Player {
		private int id;
		private String name;

		public int getId() {
			return id;
		}

		public void setId(int id) {
			this.id = id;
		}

		public String getName() {
			return name;
		}

		public void setName(String name) {
			this.name = name;
		}
	}

	public static class Transfer {
		private String date;
		private String type;
		private TransferTeams teams;

		public String getDate() {
			return date;
		}

		public void setDate(String date) {
			this.date = date;
		}

		public String getType() {
			return type;
		}

		public void setType(String type) {
			this.type = type;
		}

		public TransferTeams getTeams() {
			return teams;
		}

		public void setTeams(TransferTeams teams) {
			this.teams = teams;
		}
	}

	public static class TransferTeams {
		private Team in;
		private Team out;

		public Team getIn() {
			return in;
		}

		public void setIn(Team in) {
			this.in = in;
		}

		public Team getOut() {
			return out;
		}

		public void setOut(Team out) {
			this.out = out;
		}
	}

	public static class Team {
		private int id;
		private String name;
		private String logo;

		public int getId() {
			return id;
		}

		public void setId(int id) {
			this.id = id;
		}

		public String getName() {
			return name;
		}

		public void setName(String name) {
			this.name = name;
		}

		public String getLogo() {
			return logo;
		}

		public void setLogo(String logo) {
			this.logo = logo;
		}
	}
}
}