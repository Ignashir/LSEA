package org.example.analysis;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Immutable container for the results produced by one analysis run
 * (either sequential or parallel).
 */
public class AnalysisResult {

    /** Per-season statistics collected during the run. */
    private final List<SeasonStats> seasonStats;

    /** Records of matches where total goals scored was 5 or more. */
    private final ConcurrentLinkedQueue<String> highScoringMatches;

    /** Total fouls per team accumulated across all seasons. */
    private final ConcurrentHashMap<String, Integer> globalTeamFouls;

    /** Wall-clock duration of the analysis in milliseconds. */
    private final long durationMs;

    /**
     * @param seasonStats        list of per-season results
     * @param highScoringMatches thread-safe queue of high-scoring match records
     * @param globalTeamFouls    thread-safe map of team to total fouls
     * @param durationMs         elapsed time in milliseconds
     */
    public AnalysisResult(List<SeasonStats> seasonStats,
                          ConcurrentLinkedQueue<String> highScoringMatches,
                          ConcurrentHashMap<String, Integer> globalTeamFouls,
                          long durationMs) {
        this.seasonStats = seasonStats;
        this.highScoringMatches = highScoringMatches;
        this.globalTeamFouls = globalTeamFouls;
        this.durationMs = durationMs;
    }

    /** @return per-season statistics */
    public List<SeasonStats> getSeasonStats() { return seasonStats; }

    /** @return high-scoring match records */
    public ConcurrentLinkedQueue<String> getHighScoringMatches() { return highScoringMatches; }

    /** @return global team foul totals */
    public ConcurrentHashMap<String, Integer> getGlobalTeamFouls() { return globalTeamFouls; }

    /** @return duration in milliseconds */
    public long getDurationMs() { return durationMs; }
}