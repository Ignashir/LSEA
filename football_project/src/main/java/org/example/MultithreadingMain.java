package org.example;

import org.example.analysis.AnalysisResult;
import org.example.analysis.DataGenerator;
import org.example.analysis.ParallelAnalyzer;
import org.example.analysis.SeasonStats;
import org.example.analysis.SequentialAnalyzer;

import java.util.HashMap;
import java.util.Map;

/**
 * Entry point for the multithreading benchmark.
 *
 * <p>Workflow:
 * <ol>
 *   <li>Generate season seeds (no Match objects stored in memory).</li>
 *   <li>Analyse sequentially and record elapsed time.</li>
 *   <li>Analyse in parallel with 2, 3, 4, 6 and 8 threads, recording each time.</li>
 *   <li>Print a benchmark table with speedup ratios.</li>
 * </ol>
 *
 * <p>Matches are generated on the fly inside each {@link org.example.analysis.SeasonAnalyzer}
 * using the season seed, so memory usage stays constant regardless of dataset size.
 */
public class MultithreadingMain {

    /** Number of seasons to analyse. */
    private static final int NUMBER_OF_SEASONS =500;

    /** Matches generated and analysed per season. */
    private static final int MATCHES_PER_SEASON = 10000;

    /** Thread counts used for the parallel benchmark runs. */
    private static final int[] THREAD_COUNTS = {2, 3, 4, 6, 8};

    /**
     * Main method – generates season seeds, runs analyses, prints results.
     *
     * @param args command-line arguments (unused)
     */
    public static void main(String[] args) {
        System.out.println("Dataset: " + NUMBER_OF_SEASONS + " seasons x "
                + MATCHES_PER_SEASON + " matches = "
                + (long) NUMBER_OF_SEASONS * MATCHES_PER_SEASON + " matches total");
        System.out.println("(matches generated on the fly — no heap overflow)\n");

        // Step 1: generate only seeds, not match objects
        System.out.println("Generating season seeds");
        Map<String, Long> seasonSeeds = DataGenerator.generateSeasonSeeds(NUMBER_OF_SEASONS);
        System.out.println("Seeds ready: " + seasonSeeds.size() + " seasons\n");

        // Step 2: sequential baseline
        System.out.println("Running sequential analysis");
        SequentialAnalyzer sequential = new SequentialAnalyzer(MATCHES_PER_SEASON);
        AnalysisResult seqResult = sequential.analyze(seasonSeeds);
        printTopTeams(seqResult, "Sequential");

        // Step 3: parallel with varying thread counts
        long[] parallelTimes = new long[THREAD_COUNTS.length];
        for (int i = 0; i < THREAD_COUNTS.length; i++) {
            int t = THREAD_COUNTS[i];
            System.out.println("Running parallel analysis with " + t + " threads");
            ParallelAnalyzer parallel = new ParallelAnalyzer(t, MATCHES_PER_SEASON);
            AnalysisResult parResult = parallel.analyze(seasonSeeds);
            parallelTimes[i] = parResult.getDurationMs();
            printTopTeams(parResult, "Parallel-" + t);
        }

        // Step 4: benchmark summary
        printBenchmarkTable(seqResult.getDurationMs(), parallelTimes);
    }

    /**
     * Prints the top 5 teams by total points across all seasons.
     *
     * @param result result of an analysis run
     * @param label  display label for this run
     */
    private static void printTopTeams(AnalysisResult result, String label) {
        System.out.println("\nTop teams [" + label + "]");

        Map<String, Integer> totals = new HashMap<>();
        for (SeasonStats ss : result.getSeasonStats()) {
            ss.getTeamPoints().forEach((team, pts) -> totals.merge(team, pts, Integer::sum));
        }

        totals.entrySet().stream()
                .sorted((a, b) -> b.getValue() - a.getValue())
                .limit(5)
                .forEach(e -> System.out.println("  " + e.getKey() + ": " + e.getValue() + " pts"));

        System.out.println("  High-scoring matches: " + result.getHighScoringMatches().size());

        result.getGlobalTeamFouls().entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .ifPresent(e -> System.out.println("  Most fouling team: "
                        + e.getKey() + " (" + e.getValue() + " fouls)"));
    }

    /**
     * Prints a formatted benchmark table with speedup ratios.
     *
     * @param seqMs       sequential run time in ms
     * @param parallelMs  array of parallel run times in ms
     */
    private static void printBenchmarkTable(long seqMs, long[] parallelMs) {
        System.out.println("RESULTS");
        System.out.printf("%-20s %12s %10s%n", "Mode", "Time (ms)", "Speedup");
        System.out.printf("%-20s %12d %10s%n", "Sequential", seqMs, "1.00x");

        for (int i = 0; i < THREAD_COUNTS.length; i++) {
            double speedup = (double) seqMs / parallelMs[i];
            System.out.printf("%-20s %12d %9.2fx%n",
                    "Parallel-" + THREAD_COUNTS[i], parallelMs[i], speedup);
        }

    }
}