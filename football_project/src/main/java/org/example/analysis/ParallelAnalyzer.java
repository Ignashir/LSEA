package org.example.analysis;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Analyses all seasons in parallel using a fixed-size thread pool.
 * Each season is submitted as an independent {@link SeasonAnalyzer} task.
 * Thread count is configurable so benchmarks can be run for 2, 3, 4 … N threads.
 */
public class ParallelAnalyzer {

    /** Number of worker threads in the pool. */
    private final int threadCount;

    /** Number of matches to generate per season. */
    private final int matchesPerSeason;

    /**
     * @param threadCount      number of threads to use
     * @param matchesPerSeason matches to generate and analyse per season
     */
    public ParallelAnalyzer(int threadCount, int matchesPerSeason) {
        this.threadCount = threadCount;
        this.matchesPerSeason = matchesPerSeason;
    }

    /**
     * Submits all seasons to the thread pool and waits for all to complete.
     *
     * @param seasonSeeds map of season label to random seed
     * @return {@link AnalysisResult} containing stats, timing and shared structures
     */
    public AnalysisResult analyze(Map<String, Long> seasonSeeds) {
        ConcurrentLinkedQueue<String> highScoringMatches = new ConcurrentLinkedQueue<>();
        ConcurrentHashMap<String, Integer> globalTeamFouls = new ConcurrentHashMap<>();
        AtomicInteger processedSeasons = new AtomicInteger(0);
        List<SeasonStats> allStats = new ArrayList<>();

        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        List<Future<SeasonStats>> futures = new ArrayList<>();

        System.out.println("\nPARALLEL ANALYSIS START [threads=" + threadCount + "]");
        System.out.println("Seasons to process: " + seasonSeeds.size());

        long start = System.currentTimeMillis();

        for (Map.Entry<String, Long> entry : seasonSeeds.entrySet()) {
            SeasonAnalyzer task = new SeasonAnalyzer(
                    entry.getKey(),
                    entry.getValue(),
                    matchesPerSeason,
                    highScoringMatches,
                    globalTeamFouls,
                    processedSeasons
            );
            futures.add(executor.submit(task));
        }

        for (Future<SeasonStats> future : futures) {
            try {
                allStats.add(future.get());
            } catch (Exception e) {
                System.err.println("Thread error: " + e.getMessage());
            }
        }

        executor.shutdown();

        long end = System.currentTimeMillis();
        long duration = end - start;

        System.out.println("PARALLEL ANALYSIS DONE [threads=" + threadCount + "]");
        System.out.println("Time: " + duration + " ms");
        System.out.println("High-scoring matches found: " + highScoringMatches.size());
        System.out.println("Teams in foul map: " + globalTeamFouls.size());

        return new AnalysisResult(allStats, highScoringMatches, globalTeamFouls, duration);
    }
}