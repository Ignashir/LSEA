package org.example.analysis;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Analyses all seasons sequentially (single thread).
 * Provides a baseline execution time to compare against parallel solutions.
 */
public class SequentialAnalyzer {

    /** Number of matches to generate per season. */
    private final int matchesPerSeason;

    /**
     * @param matchesPerSeason matches to generate and analyse per season
     */
    public SequentialAnalyzer(int matchesPerSeason) {
        this.matchesPerSeason = matchesPerSeason;
    }

    /**
     * Runs sequential analysis over all seasons one after another in the calling thread.
     *
     * @param seasonSeeds map of season label to random seed
     * @return {@link AnalysisResult} containing stats, timing and shared structures
     */
    public AnalysisResult analyze(Map<String, Long> seasonSeeds) {
        ConcurrentLinkedQueue<String> highScoringMatches = new ConcurrentLinkedQueue<>();
        ConcurrentHashMap<String, Integer> globalTeamFouls = new ConcurrentHashMap<>();
        AtomicInteger processedSeasons = new AtomicInteger(0);
        List<SeasonStats> allStats = new ArrayList<>();

        System.out.println("\nSEQUENTIAL ANALYSIS START");
        System.out.println("Seasons to process: " + seasonSeeds.size());

        long start = System.currentTimeMillis();

        for (Map.Entry<String, Long> entry : seasonSeeds.entrySet()) {
            SeasonAnalyzer analyzer = new SeasonAnalyzer(
                    entry.getKey(),
                    entry.getValue(),
                    matchesPerSeason,
                    highScoringMatches,
                    globalTeamFouls,
                    processedSeasons
            );
            try {
                allStats.add(analyzer.call());
            } catch (Exception e) {
                System.err.println("Error in season " + entry.getKey() + ": " + e.getMessage());
            }
        }

        long end = System.currentTimeMillis();
        long duration = end - start;

        System.out.println("SEQUENTIAL ANALYSIS DONE");
        System.out.println("Time: " + duration + " ms");
        System.out.println("High-scoring matches found: " + highScoringMatches.size());
        System.out.println("Teams in foul map: " + globalTeamFouls.size());

        return new AnalysisResult(allStats, highScoringMatches, globalTeamFouls, duration);
    }
}