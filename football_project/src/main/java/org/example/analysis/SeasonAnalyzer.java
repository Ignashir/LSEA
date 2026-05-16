package org.example.analysis;

import org.example.match.Match;

import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.Random;

/**
 * Analyses a single season's matches in a dedicated thread.
 * Implements {@link Callable} so the result can be retrieved via {@link java.util.concurrent.Future}.
 * Matches are generated on the fly from a seed — no large list is held in memory.
 *
 * <p><b>Critical section 1</b>: adding high-scoring matches to the shared
 * {@code highScoringMatches} {@link ConcurrentLinkedQueue}.</p>
 *
 * <p><b>Critical section 2</b>: updating the shared {@code globalTeamFouls}
 * {@link ConcurrentHashMap} with per-team foul totals.</p>
 */
public class SeasonAnalyzer implements Callable<SeasonStats> {

    /** Label identifying this season, e.g. "2020/2021". */
    private final String seasonLabel;

    /** Random seed used to reproduce the match list for this season. */
    private final long seed;

    /** Number of matches to generate and analyse for this season. */
    private final int matchesPerSeason;

    /**
     * Shared thread-safe queue where matches with total goals >= 5 are recorded.
     * CRITICAL SECTION 1 – multiple threads write here concurrently.
     */
    private final ConcurrentLinkedQueue<String> highScoringMatches;

    /**
     * Shared thread-safe map accumulating total fouls per team across all seasons.
     * CRITICAL SECTION 2 – multiple threads merge values here concurrently.
     */
    private final ConcurrentHashMap<String, Integer> globalTeamFouls;

    /** Shared counter tracking how many seasons have been fully processed. */
    private final AtomicInteger processedSeasons;

    /**
     * @param seasonLabel        label for this season
     * @param seed               random seed for match generation
     * @param matchesPerSeason   number of matches to generate
     * @param highScoringMatches shared queue for high-scoring match records
     * @param globalTeamFouls    shared map for team foul accumulation
     * @param processedSeasons   shared counter of completed seasons
     */
    public SeasonAnalyzer(String seasonLabel,
                          long seed,
                          int matchesPerSeason,
                          ConcurrentLinkedQueue<String> highScoringMatches,
                          ConcurrentHashMap<String, Integer> globalTeamFouls,
                          AtomicInteger processedSeasons) {
        this.seasonLabel = seasonLabel;
        this.seed = seed;
        this.matchesPerSeason = matchesPerSeason;
        this.highScoringMatches = highScoringMatches;
        this.globalTeamFouls = globalTeamFouls;
        this.processedSeasons = processedSeasons;
    }

    /**
     * Runs the season analysis: generates matches on the fly, computes standings,
     * and populates shared thread-safe structures.
     *
     * @return {@link SeasonStats} with full standings for this season
     * @throws Exception if interrupted
     */
    @Override
    public SeasonStats call() throws Exception {
        SeasonStats stats = new SeasonStats(seasonLabel);
        Random rng = new Random(seed);

        for (int i = 0; i < matchesPerSeason; i++) {
            Match m = DataGenerator.generateMatch(rng, i);

            String host = m.getHost();
            String guest = m.getGuest();
            int hostGoals = m.getHostPoints();
            int guestGoals = m.getGuestPoints();

            stats.addMatchResult(
                    host, guest,
                    hostGoals, guestGoals,
                    m.getHostYellowCards(), m.getGuestYellowCards(),
                    m.getHostRedCards(), m.getGuestRedCards(),
                    m.getHostFouls(), m.getGuestFouls()
            );

            if (hostGoals + guestGoals >= 5) {
                highScoringMatches.offer(
                        seasonLabel + " | " + host + " " + hostGoals + "-" + guestGoals + " " + guest
                );
            }

            globalTeamFouls.merge(host, m.getHostFouls(), Integer::sum);
            globalTeamFouls.merge(guest, m.getGuestFouls(), Integer::sum);
            heavyCompute(stats, i);
        }

//        int done = processedSeasons.incrementAndGet();
//        System.out.println("[" + Thread.currentThread().getName()
//                + "] Done: " + seasonLabel + " (" + done + " seasons complete)");

        return stats;
    }

    /**
     * Performs CPU-intensive calculations on accumulated season data.
     * Computes a simple correlation metric between goals scored and fouls per team.
     * This is the main source of computational load for the benchmark.
     *
     * @param stats current season stats
     * @param matchIndex current match index (used to throttle computation frequency)
     */
    private void heavyCompute(SeasonStats stats, int matchIndex) {
        double sumX = 0, sumY = 0, sumXY = 0, sumX2 = 0, sumY2 = 0;
        int n = 0;

        for (String team : stats.getTeamGoalsScored().keySet()) {
            double goals = stats.getTeamGoalsScored().getOrDefault(team, 0);
            double fouls = stats.getTeamFouls().getOrDefault(team, 0);
            sumX  += goals;
            sumY  += fouls;
            sumXY += goals * fouls;
            sumX2 += goals * goals;
            sumY2 += fouls * fouls;
            n++;
        }

        if (n > 1) {
            double numerator = n * sumXY - sumX * sumY;
            double denominator = Math.sqrt((n * sumX2 - sumX * sumX) * (n * sumY2 - sumY * sumY));
            if (denominator != 0) {
                @SuppressWarnings("unused")
                double pearson = numerator / denominator;
            }
        }
    }
}