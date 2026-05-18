package org.example.analysis;

import java.util.HashMap;
import java.util.Map;

/**
 * Holds aggregated statistics for a single league season.
 * Each team's points, goals scored, goals conceded, yellow cards, red cards and fouls are stored.
 */
public class SeasonStats {

    /** Season identifier, e.g. "2020/2021". */
    private final String season;

    /** Maps team name to its accumulated points. */
    private final Map<String, Integer> teamPoints = new HashMap<>();

    /** Maps team name to total goals scored. */
    private final Map<String, Integer> teamGoalsScored = new HashMap<>();

    /** Maps team name to total goals conceded. */
    private final Map<String, Integer> teamGoalsConceded = new HashMap<>();

    /** Maps team name to total yellow cards received. */
    private final Map<String, Integer> teamYellowCards = new HashMap<>();

    /** Maps team name to total red cards received. */
    private final Map<String, Integer> teamRedCards = new HashMap<>();

    /** Maps team name to total fouls committed. */
    private final Map<String, Integer> teamFouls = new HashMap<>();

    /**
     * @param season season label
     */
    public SeasonStats(String season) {
        this.season = season;
    }

    /** @return season label */
    public String getSeason() { return season; }

    /** @return points map */
    public Map<String, Integer> getTeamPoints() { return teamPoints; }

    /** @return goals scored map */
    public Map<String, Integer> getTeamGoalsScored() { return teamGoalsScored; }

    /** @return goals conceded map */
    public Map<String, Integer> getTeamGoalsConceded() { return teamGoalsConceded; }

    /** @return yellow cards map */
    public Map<String, Integer> getTeamYellowCards() { return teamYellowCards; }

    /** @return red cards map */
    public Map<String, Integer> getTeamRedCards() { return teamRedCards; }

    /** @return fouls map */
    public Map<String, Integer> getTeamFouls() { return teamFouls; }

    /**
     * Adds match result for both teams into the stats maps.
     *
     * @param hostTeam   name of the host team
     * @param guestTeam  name of the guest team
     * @param hostGoals  goals scored by host
     * @param guestGoals goals scored by guest
     * @param hostYellow yellow cards for host
     * @param guestYellow yellow cards for guest
     * @param hostRed    red cards for host
     * @param guestRed   red cards for guest
     * @param hostFouls  fouls by host
     * @param guestFouls fouls by guest
     */
    public void addMatchResult(String hostTeam, String guestTeam,
                               int hostGoals, int guestGoals,
                               int hostYellow, int guestYellow,
                               int hostRed, int guestRed,
                               int hostFouls, int guestFouls) {
        ensureTeam(hostTeam);
        ensureTeam(guestTeam);

        if (hostGoals > guestGoals) {
            teamPoints.merge(hostTeam, 3, Integer::sum);
        } else if (hostGoals == guestGoals) {
            teamPoints.merge(hostTeam, 1, Integer::sum);
            teamPoints.merge(guestTeam, 1, Integer::sum);
        } else {
            teamPoints.merge(guestTeam, 3, Integer::sum);
        }

        teamGoalsScored.merge(hostTeam, hostGoals, Integer::sum);
        teamGoalsScored.merge(guestTeam, guestGoals, Integer::sum);
        teamGoalsConceded.merge(hostTeam, guestGoals, Integer::sum);
        teamGoalsConceded.merge(guestTeam, hostGoals, Integer::sum);
        teamYellowCards.merge(hostTeam, hostYellow, Integer::sum);
        teamYellowCards.merge(guestTeam, guestYellow, Integer::sum);
        teamRedCards.merge(hostTeam, hostRed, Integer::sum);
        teamRedCards.merge(guestTeam, guestRed, Integer::sum);
        teamFouls.merge(hostTeam, hostFouls, Integer::sum);
        teamFouls.merge(guestTeam, guestFouls, Integer::sum);
    }

    /**
     * Initialises a team entry with zero values if not already present.
     *
     * @param team team name
     */
    private void ensureTeam(String team) {
        teamPoints.putIfAbsent(team, 0);
        teamGoalsScored.putIfAbsent(team, 0);
        teamGoalsConceded.putIfAbsent(team, 0);
        teamYellowCards.putIfAbsent(team, 0);
        teamRedCards.putIfAbsent(team, 0);
        teamFouls.putIfAbsent(team, 0);
    }

    @Override
    public String toString() {
        return "SeasonStats{season='" + season + "', teams=" + teamPoints.size() + "}";
    }
}