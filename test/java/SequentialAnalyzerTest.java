package org.example.analysis;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link SequentialAnalyzer}.
 *
 * <p>{@link SequentialAnalyzer} processes all seasons on the calling thread,
 * acting as the baseline reference implementation.  These tests verify:</p>
 * <ul>
 *   <li>That {@code analyze()} returns a non-null {@link AnalysisResult}.</li>
 *   <li>That all supplied seasons produce a corresponding {@link SeasonStats}.</li>
 *   <li>That high-scoring matches are collected correctly.</li>
 *   <li>That the global foul map is populated for every processed season.</li>
 *   <li>That the measured duration is non-negative.</li>
 *   <li>That an empty seed map results in an empty-but-valid result.</li>
 *   <li>That results match those produced by {@link ParallelAnalyzer} for the
 *       same seeds (equivalence baseline).</li>
 * </ul>
 *
 * <p>No mocks are required because the class has no external dependencies
 * beyond {@link DataGenerator} and standard Java collections.</p>
 */
class SequentialAnalyzerTest {

    // ────────────────────────────────────────────────────────────────────────
    // Helper
    // ────────────────────────────────────────────────────────────────────────

    /**
     * Returns a deterministic seed map with the given number of seasons,
     * rooted at the year 2000.
     *
     * @param count number of seasons to generate seeds for
     * @return map of season label to random seed
     */
    private Map<String, Long> seeds(int count) {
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
        SequentialAnalyzer analyzer = new SequentialAnalyzer(10);

        // Act
        AnalysisResult result = analyzer.analyze(seeds(3));

        // Assert
        assertNotNull(result, "analyze() must never return null");
    }

    /**
     * Verifies that the number of {@link SeasonStats} equals the number of
     * input seasons.
     */
    @Test
    @DisplayName("analyze() produces one SeasonStats per input season")
    void analyze_seasonStatsCountMatchesInputSeasons() {
        // Arrange
        int seasonCount = 4;
        SequentialAnalyzer analyzer = new SequentialAnalyzer(10);

        // Act
        AnalysisResult result = analyzer.analyze(seeds(seasonCount));

        // Assert
        assertEquals(seasonCount, result.getSeasonStats().size(),
                "One SeasonStats entry must exist for each input season");
    }

    /**
     * Verifies that every {@link SeasonStats} in the result has a non-null,
     * non-empty season label.
     */
    @Test
    @DisplayName("analyze() every SeasonStats has a non-null season label")
    void analyze_everySeasonStatsHasNonNullLabel() {
        // Arrange
        SequentialAnalyzer analyzer = new SequentialAnalyzer(10);

        // Act
        AnalysisResult result = analyzer.analyze(seeds(3));

        // Assert
        result.getSeasonStats().forEach(ss ->
                assertNotNull(ss.getSeason(), "Each SeasonStats must have a non-null season label"));
    }

    // ════════════════════════════════════════════════════════════════════════
    // analyze() — high-scoring matches
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that the high-scoring matches queue is non-null after analysis.
     */
    @Test
    @DisplayName("analyze() highScoringMatches queue is non-null")
    void analyze_highScoringMatchesQueueIsNonNull() {
        // Arrange
        SequentialAnalyzer analyzer = new SequentialAnalyzer(10);

        // Act
        AnalysisResult result = analyzer.analyze(seeds(2));

        // Assert
        assertNotNull(result.getHighScoringMatches(),
                "highScoringMatches queue must not be null");
    }

    /**
     * Verifies that with enough matches per season, at least one high-scoring
     * match is recorded.
     */
    @Test
    @DisplayName("analyze() records high-scoring matches when matches-per-season is large enough")
    void analyze_withManyMatches_recordsHighScoringMatches() {
        // Arrange
        SequentialAnalyzer analyzer = new SequentialAnalyzer(200);

        // Act
        AnalysisResult result = analyzer.analyze(seeds(2));

        // Assert
        assertFalse(result.getHighScoringMatches().isEmpty(),
                "At least one high-scoring match must be found with 200 matches per season");
    }

    // ════════════════════════════════════════════════════════════════════════
    // analyze() — global foul map
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that the global team foul map is non-null and non-empty after
     * analysis.
     */
    @Test
    @DisplayName("analyze() populates globalTeamFouls map after processing seasons")
    void analyze_globalTeamFoulsMapIsPopulated() {
        // Arrange
        SequentialAnalyzer analyzer = new SequentialAnalyzer(50);

        // Act
        AnalysisResult result = analyzer.analyze(seeds(2));

        // Assert
        assertFalse(result.getGlobalTeamFouls().isEmpty(),
                "globalTeamFouls must contain entries after at least one season");
    }

    /**
     * Verifies that every entry in the global foul map has a positive foul
     * count (no zero or negative values can arise from summation of positive
     * values).
     */
    @Test
    @DisplayName("analyze() all foul counts in globalTeamFouls are positive")
    void analyze_allFoulCountsArePositive() {
        // Arrange
        SequentialAnalyzer analyzer = new SequentialAnalyzer(30);

        // Act
        AnalysisResult result = analyzer.analyze(seeds(2));

        // Assert
        result.getGlobalTeamFouls().values().forEach(fouls ->
                assertTrue(fouls > 0, "Every team foul count must be positive"));
    }

    // ════════════════════════════════════════════════════════════════════════
    // analyze() — timing
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that the reported wall-clock duration is non-negative.
     */
    @Test
    @DisplayName("analyze() reported duration is non-negative")
    void analyze_durationIsNonNegative() {
        // Arrange
        SequentialAnalyzer analyzer = new SequentialAnalyzer(10);

        // Act
        AnalysisResult result = analyzer.analyze(seeds(2));

        // Assert
        assertTrue(result.getDurationMs() >= 0,
                "Reported duration must be >= 0 ms");
    }

    // ════════════════════════════════════════════════════════════════════════
    // analyze() — empty input
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that passing an empty season map yields an empty-but-valid
     * {@link AnalysisResult} (no seasons processed, no stats, empty foul map).
     */
    @Test
    @DisplayName("analyze() with empty season map returns valid but empty AnalysisResult")
    void analyze_emptySeasonMap_returnsEmptyValidResult() {
        // Arrange
        SequentialAnalyzer analyzer = new SequentialAnalyzer(10);

        // Act
        AnalysisResult result = analyzer.analyze(new HashMap<>());

        // Assert
        assertNotNull(result);
        assertTrue(result.getSeasonStats().isEmpty(),
                "SeasonStats must be empty for empty input");
        assertTrue(result.getGlobalTeamFouls().isEmpty(),
                "Foul map must be empty for empty input");
    }

    // ════════════════════════════════════════════════════════════════════════
    // analyze() — equivalence with ParallelAnalyzer
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that the sequential and parallel analyzers produce the same
     * count of {@link SeasonStats} for the same seed map.
     *
     * <p>This confirms that parallel execution does not drop any season.</p>
     */
    @Test
    @DisplayName("Sequential and Parallel analyzers process the same number of seasons")
    void analyze_sequentialAndParallelProcessSameSeasonCount() {
        // Arrange
        Map<String, Long> sharedSeeds = seeds(5);
        SequentialAnalyzer sequential = new SequentialAnalyzer(20);
        ParallelAnalyzer parallel = new ParallelAnalyzer(3, 20);

        // Act
        AnalysisResult seqResult = sequential.analyze(sharedSeeds);
        AnalysisResult parResult = parallel.analyze(sharedSeeds);

        // Assert
        assertEquals(seqResult.getSeasonStats().size(),
                parResult.getSeasonStats().size(),
                "Both analyzers must process the same number of seasons");
    }
}