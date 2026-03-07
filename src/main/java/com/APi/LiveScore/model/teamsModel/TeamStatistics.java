package com.APi.LiveScore.model.teamsModel;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonProperty;

public class TeamStatistics {

	    private League league;
	    private TeamStatic team;
	    private String form;
	    private Fixtures fixtures;
	    private Goals goals;
	    private Biggest biggest;
	    private CleanSheet clean_sheet;
	    private CleanSheet failed_to_score;
	    private Penalty penalty;
	    private List<Lineup> lineups;
	    private Cards cards;
		public League getLeague() {
			return league;
		}
		public void setLeague(League league) {
			this.league = league;
		}
		public TeamStatic getTeam() {
			return team;
		}
		public void setTeam(TeamStatic team) {
			this.team = team;
		}
		public String getForm() {
			return form;
		}
		public void setForm(String form) {
			this.form = form;
		}
		public Fixtures getFixtures() {
			return fixtures;
		}
		public void setFixtures(Fixtures fixtures) {
			this.fixtures = fixtures;
		}
		public Goals getGoals() {
			return goals;
		}
		public void setGoals(Goals goals) {
			this.goals = goals;
		}
		public Biggest getBiggest() {
			return biggest;
		}
		public void setBiggest(Biggest biggest) {
			this.biggest = biggest;
		}
		public CleanSheet getClean_sheet() {
			return clean_sheet;
		}
		public void setClean_sheet(CleanSheet clean_sheet) {
			this.clean_sheet = clean_sheet;
		}
		public CleanSheet getFailed_to_score() {
			return failed_to_score;
		}
		public void setFailed_to_score(CleanSheet failed_to_score) {
			this.failed_to_score = failed_to_score;
		}
		public Penalty getPenalty() {
			return penalty;
		}
		public void setPenalty(Penalty penalty) {
			this.penalty = penalty;
		}
		public List<Lineup> getLineups() {
			return lineups;
		}
		public void setLineups(List<Lineup> lineups) {
			this.lineups = lineups;
		}
		public Cards getCards() {
			return cards;
		}
		public void setCards(Cards cards) {
			this.cards = cards;
		}

	    

}
class League {
    private int id;
    private String name;
    private String country;
    private String logo;
    private String flag;
    private int season;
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
	public String getCountry() {
		return country;
	}
	public void setCountry(String country) {
		this.country = country;
	}
	public String getLogo() {
		return logo;
	}
	public void setLogo(String logo) {
		this.logo = logo;
	}
	public String getFlag() {
		return flag;
	}
	public void setFlag(String flag) {
		this.flag = flag;
	}
	public int getSeason() {
		return season;
	}
	public void setSeason(int season) {
		this.season = season;
	}
    
}

class TeamStatic {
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
 class Fixtures {
    private CommonObject played;
    private CommonObject wins;
    private CommonObject draws;
    private CommonObject loses;
	public CommonObject getPlayed() {
		return played;
	}
	public void setPlayed(CommonObject played) {
		this.played = played;
	}
	public CommonObject getWins() {
		return wins;
	}
	public void setWins(CommonObject wins) {
		this.wins = wins;
	}
	public CommonObject getDraws() {
		return draws;
	}
	public void setDraws(CommonObject draws) {
		this.draws = draws;
	}
	public CommonObject getLoses() {
		return loses;
	}
	public void setLoses(CommonObject loses) {
		this.loses = loses;
	}
    
    
}
 
class CommonObject {
	    private int home;
	    private int away;
	    private int total;
		public int getHome() {
			return home;
		}
		public void setHome(int home) {
			this.home = home;
		}
		public int getAway() {
			return away;
		}
		public void setAway(int away) {
			this.away = away;
		}
		public int getTotal() {
			return total;
		}
		public void setTotal(int total) {
			this.total = total;
		}
	    
	}

 class Goals {
	@JsonProperty("for")
    private GoalDetail forGoals;
    private GoalDetail against;
	public GoalDetail getForGoals() {
		return forGoals;
	}
	public void setForGoals(GoalDetail forGoals) {
		this.forGoals = forGoals;
	}
	public GoalDetail getAgainst() {
		return against;
	}
	public void setAgainst(GoalDetail against) {
		this.against = against;
	}
}

class GoalDetail {
    private GoalTotal total;
    private GoalAverage average;
    private Map<String, GoalMinute> minute;
    private Map<String, UnderOver> under_over;
	public GoalTotal getTotal() {
		return total;
	}
	public void setTotal(GoalTotal total) {
		this.total = total;
	}
	public GoalAverage getAverage() {
		return average;
	}
	public void setAverage(GoalAverage average) {
		this.average = average;
	}
	public Map<String, GoalMinute> getMinute() {
		return minute;
	}
	public void setMinute(Map<String, GoalMinute> minute) {
		this.minute = minute;
	}
	public Map<String, UnderOver> getUnder_over() {
		return under_over;
	}
	public void setUnder_over(Map<String, UnderOver> under_over) {
		this.under_over = under_over;
	}
    
}

class GoalAverage {
    private String home;
    private String away;
    private String total;
	public String getHome() {
		return home;
	}
	public void setHome(String home) {
		this.home = home;
	}
	public String getAway() {
		return away;
	}
	public void setAway(String away) {
		this.away = away;
	}
	public String getTotal() {
		return total;
	}
	public void setTotal(String total) {
		this.total = total;
	}
    
}

 class GoalTotal {
    private Integer home;
    private Integer away;
    private Integer total;
	public Integer getHome() {
		return home;
	}
	public void setHome(Integer home) {
		this.home = home;
	}
	public Integer getAway() {
		return away;
	}
	public void setAway(Integer away) {
		this.away = away;
	}
	public Integer getTotal() {
		return total;
	}
	public void setTotal(Integer total) {
		this.total = total;
	}
    
}

 class GoalMinute {
	    private Integer total;
	    private String percentage;
		public Integer getTotal() {
			return total;
		}
		public void setTotal(Integer total) {
			this.total = total;
		}
		public String getPercentage() {
			return percentage;
		}
		public void setPercentage(String percentage) {
			this.percentage = percentage;
		}
	    
	}



class UnderOver {
	    private int over;
	    private int under;
		public int getOver() {
			return over;
		}
		public void setOver(int over) {
			this.over = over;
		}
		public int getUnder() {
			return under;
		}
		public void setUnder(int under) {
			this.under = under;
		}
	}

class Biggest {
    private Streak streak;
    private BiggestScore wins;
    private BiggestScore loses;
    private BiggestGoals goals;
	public Streak getStreak() {
		return streak;
	}
	public void setStreak(Streak streak) {
		this.streak = streak;
	}
	public BiggestScore getWins() {
		return wins;
	}
	public void setWins(BiggestScore wins) {
		this.wins = wins;
	}
	public BiggestScore getLoses() {
		return loses;
	}
	public void setLoses(BiggestScore loses) {
		this.loses = loses;
	}
	public BiggestGoals getGoals() {
		return goals;
	}
	public void setGoals(BiggestGoals goals) {
		this.goals = goals;
	}
}

class Streak {
    private int wins;
    private int draws;
    private int loses;
	public int getWins() {
		return wins;
	}
	public void setWins(int wins) {
		this.wins = wins;
	}
	public int getDraws() {
		return draws;
	}
	public void setDraws(int draws) {
		this.draws = draws;
	}
	public int getLoses() {
		return loses;
	}
	public void setLoses(int loses) {
		this.loses = loses;
	}
}
class BiggestScore {
    private String home;
    private String away;
	public String getHome() {
		return home;
	}
	public void setHome(String home) {
		this.home = home;
	}
	public String getAway() {
		return away;
	}
	public void setAway(String away) {
		this.away = away;
	}
}
class BiggestGoals {
	@JsonProperty("for")
    private HomeAway forGoals;
    private HomeAway against;
	public HomeAway getForGoals() {
		return forGoals;
	}
	public void setForGoals(HomeAway forGoals) {
		this.forGoals = forGoals;
	}
	public HomeAway getAgainst() {
		return against;
	}
	public void setAgainst(HomeAway against) {
		this.against = against;
	}
}
class HomeAway {
    private int home;
    private int away;
	public int getHome() {
		return home;
	}
	public void setHome(int home) {
		this.home = home;
	}
	public int getAway() {
		return away;
	}
	public void setAway(int away) {
		this.away = away;
	}
}
class CleanSheet {
    private int home;
    private int away;
    private int total;
	public int getHome() {
		return home;
	}
	public void setHome(int home) {
		this.home = home;
	}
	public int getAway() {
		return away;
	}
	public void setAway(int away) {
		this.away = away;
	}
	public int getTotal() {
		return total;
	}
	public void setTotal(int total) {
		this.total = total;
	}
}

class Penalty {
    private PenaltyStat scored;
    public PenaltyStat getScored() {
		return scored;
	}
	public void setScored(PenaltyStat scored) {
		this.scored = scored;
	}
	public PenaltyStat getMissed() {
		return missed;
	}
	public void setMissed(PenaltyStat missed) {
		this.missed = missed;
	}
	public int getTotal() {
		return total;
	}
	public void setTotal(int total) {
		this.total = total;
	}
	private PenaltyStat missed;
    private int total;
}
class PenaltyStat {
    private int total;
    private String percentage;
	public int getTotal() {
		return total;
	}
	public void setTotal(int total) {
		this.total = total;
	}
	public String getPercentage() {
		return percentage;
	}
	public void setPercentage(String percentage) {
		this.percentage = percentage;
	}
}
class Lineup {
    private String formation;
    public String getFormation() {
		return formation;
	}
	public void setFormation(String formation) {
		this.formation = formation;
	}
	public int getPlayed() {
		return played;
	}
	public void setPlayed(int played) {
		this.played = played;
	}
	private int played;
}
class Cards {
    private Map<String, CardDetail> yellow;
    private Map<String, CardDetail> red;
	public Map<String, CardDetail> getYellow() {
		return yellow;
	}
	public void setYellow(Map<String, CardDetail> yellow) {
		this.yellow = yellow;
	}
	public Map<String, CardDetail> getRed() {
		return red;
	}
	public void setRed(Map<String, CardDetail> red) {
		this.red = red;
	}
}
class CardDetail {
    private Integer total;
    private String percentage;
	public Integer getTotal() {
		return total;
	}
	public void setTotal(Integer total) {
		this.total = total;
	}
	public String getPercentage() {
		return percentage;
	}
	public void setPercentage(String percentage) {
		this.percentage = percentage;
	}
}

