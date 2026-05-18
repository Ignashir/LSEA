package org.example.analysis;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link ParallelAnalyzer}.
 *
 * <p>{@link ParallelAnalyzer} distributes season analysis across a configurable
 * fixed-size thread pool.  These tests verify:</p>
 * <ul>
 *   <li>That the returned {@link AnalysisResult} is non-null and complete.</li>
 *   <li>That the number of processed {@link SeasonStats} equals the number of input seasons.</li>
 *   <li>That high-scoring matches are collected from all seasons.</li>
 *   <li>That the global foul map is populated from all seasons.</li>
 *   <li>That the measured duration is non-negative.</li>
 *   <li>That different thread-count configurations (2, 4, 8) all produce
 *       equivalent results for the same seed set.</li>
 * </ul>
 *
 * <p>No mocks are required — the only dependency is {@link DataGenerator},
 * which is a deterministic pure function.</p>
 */
class ParallelAnalyzerTest {

    // ────────────────────────────────────────────────────────────────────────
    // Helpers
    // ────────────────────────────────────────────────────────────────────────

    /**
     * Creates a small, deterministic season-seed map used as common test input.
     *
     * @param count number of seasons
     * @return map of season label to random seed
     */
    private Map<String, Long> smallSeeds(int count) {
        return DataGenerator.generateSeasonSeeds(count);
    }

    // ════════════════════════════════════════════════════════════════════════
    // analyze() — basic correctness
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that {@code analyze()} returns a non-null {@link AnalysisResult}.
     */
    @Test
    @DisplayName("analyze() returns a non-null AnalysisResult")
    void analyze_returnsNonNullResult() {
        // Arrange
        ParallelAnalyzer analyzer = new ParallelAnalyzer(2, 10);

        // Act
        AnalysisResult result = analyzer.analyze(smallSeeds(3));

        // Assert
        assertNotNull(result, "analyze() must return a non-null AnalysisResult");
    }

    /**
     * Verifies that the number of {@link SeasonStats} objects in the result
     * equals the number of seasons supplied to {@code analyze()}.
     */
    @Test
    @DisplayName("analyze() produces one SeasonStats per input season")
    void analyze_seasonStatsCountMatchesInputSeasons() {
        // Arrange
        int seasonCount = 5;
        ParallelAnalyzer analyzer = new ParallelAnalyzer(2, 10);

        // Act
        AnalysisResult result = analyzer.analyze(smallSeeds(seasonCount));

        // Assert
        assertEquals(seasonCount, result.getSeasonStats().size(),
                "SeasonStats count must equal the number of input seasons");
    }

    /**
     * Verifies that the {@code highScoringMatches} queue in the result is
     * non-null (it may be empty for very small match counts but must not be null).
     */
    @Test
    @DisplayName("analyze() highScoringMatches queue is non-null")
    void analyze_highScoringMatchesQueueIsNonNull() {
        // Arrange
        ParallelAnalyzer analyzer = new ParallelAnalyzer(2, 10);

        // Act
        AnalysisResult result = analyzer.analyze(smallSeeds(2));

        // Assert
        assertNotNull(result.getHighScoringMatches(),
                "highScoringMatches queue must be non-null");
    }

    /**
     * Verifies that the {@code globalTeamFouls} map is non-null and populated
     * after processing several seasons with enough matches.
     */
    @Test
    @DisplayName("analyze() globalTeamFouls map is populated after processing seasons")
    void analyze_globalTeamFoulsMapIsPopulated() {
        // Arrange
        ParallelAnalyzer analyzer = new ParallelAnalyzer(2, 50);

        // Act
        AnalysisResult result = analyzer.analyze(smallSeeds(3));

        // Assert
        assertNotNull(result.getGlobalTeamFouls(), "globalTeamFouls map must be non-null");
        assertFalse(result.getGlobalTeamFouls().isEmpty(),
                "globalTeamFouls map must contain entries after processing matches");
    }

    // ════════════════════════════════════════════════════════════════════════
    // analyze() — timing
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that the reported duration in the result is non-negative.
     */
    @Test
    @DisplayName("analyze() reported duration is non-negative")
    void analyze_durationIsNonNegative() {
        // Arrange
        ParallelAnalyzer analyzer = new ParallelAnalyzer(2, 10);

        // Act
        AnalysisResult result = analyzer.analyze(smallSeeds(2));

        // Assert
        assertTrue(result.getDurationMs() >= 0,
                "Reported duration must be >= 0 ms");
    }

    // ════════════════════════════════════════════════════════════════════════
    // analyze() — thread-count invariance
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that using 2 threads and 4 threads on the same seed set produces
     * the same number of {@link SeasonStats} objects.  (Full determinism of
     * totals is verified in {@link SeasonAnalyzerTest#call_sameSeed_producesIdenticalTeamPointsMaps()}.)
     */
    @Test
    @DisplayName("analyze() with 2 vs 4 threads produces the same number of SeasonStats")
    void analyze_twoVsFourThreads_sameSeasonStatsCount() {
        // Arrange
        Map<String, Long> seeds = smallSeeds(6);
        ParallelAnalyzer twoThreads  = new ParallelAnalyzer(2, 20);
        ParallelAnalyzer fourThreads = new ParallelAnalyzer(4, 20);

        // Act
        AnalysisResult r2 = twoThreads.analyze(seeds);
        AnalysisResult r4 = fourThreads.analyze(seeds);

        // Assert
        assertEquals(r2.getSeasonStats().size(), r4.getSeasonStats().size(),
                "Both thread configurations must process the same number of seasons");
    }

    /**
     * Verifies that using 8 threads still processes every season in the input map.
     */
    @Test
    @DisplayName("analyze() with 8 threads processes all seasons")
    void analyze_eightThreads_processesAllSeasons() {
        // Arrange
        int seasonCount = 8;
        ParallelAnalyzer analyzer = new ParallelAnalyzer(8, 15);

        // Act
        AnalysisResult result = analyzer.analyze(smallSeeds(seasonCount));

        // Assert
        assertEquals(seasonCount, result.getSeasonStats().size(),
                "All " + seasonCount + " seasons must be processed with 8 threads");
    }

    // ════════════════════════════════════════════════════════════════════════
    // analyze() — empty input
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that passing an empty season map to {@code analyze()} returns a
     * valid {@link AnalysisResult} with no season stats and an empty foul map.
     */
    @Test
    @DisplayName("analyze() with empty season map returns empty-but-valid AnalysisResult")
    void analyze_emptySeasonMap_returnsEmptyResult() {
        // Arrange
        ParallelAnalyzer analyzer = new ParallelAnalyzer(2, 10);

        // Act
        AnalysisResult result = analyzer.analyze(new HashMap<>());

        // Assert
        assertNotNull(result, "Result must not be null even for empty input");
        assertTrue(result.getSeasonStats().isEmpty(),
                "SeasonStats must be empty when no seasons were provided");
        assertTrue(result.getGlobalTeamFouls().isEmpty(),
                "Foul map must be empty when no seasons were provided");
    }

    // ════════════════════════════════════════════════════════════════════════
    // analyze() — high-scoring matches collected from multiple seasons
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that with enough matches per season the high-scoring queue
     * receives entries from multiple seasons (i.e. parallel merging works).
     */
    @Test
    @DisplayName("analyze() collects high-scoring matches across all processed seasons")
    void analyze_highScoringMatchesCollectedAcrossAllSeasons() {
        // Arrange — 200 matches per season almost guarantees high-scoring entries
        ParallelAnalyzer analyzer = new ParallelAnalyzer(4, 200);

        // Act
        AnalysisResult result = analyzer.analyze(smallSeeds(4));

        // Assert
        assertFalse(result.getHighScoringMatches().isEmpty(),
                "High-scoring matches must be collected with 200 matches per season");
    }
}