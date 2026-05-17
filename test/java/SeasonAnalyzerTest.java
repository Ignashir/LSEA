package org.example.analysis;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link SeasonAnalyzer}.
 *
 * <p>{@link SeasonAnalyzer} is a {@link java.util.concurrent.Callable} that
 * processes a single football season in one thread.  These tests verify:</p>
 * <ul>
 *   <li>That {@code call()} returns a non-null {@link SeasonStats}.</li>
 *   <li>That the season label is propagated correctly to the stats object.</li>
 *   <li>That high-scoring matches are added to the shared queue.</li>
 *   <li>That team fouls are merged into the shared map.</li>
 *   <li>That the processed-seasons counter is incremented (when uncommented).</li>
 *   <li>That the same seed always produces the same result (reproducibility).</li>
 * </ul>
 *
 * <p>No mocks are required because {@link SeasonAnalyzer} only depends on
 * {@link DataGenerator} and standard Java concurrency utilities.</p>
 */
class SeasonAnalyzerTest {

    // ════════════════════════════════════════════════════════════════════════
    // call() — basic correctness
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that {@code call()} returns a non-null {@link SeasonStats}
     * with the correct season label.
     *
     * @throws Exception if the callable is interrupted
     */
    @Test
    @DisplayName("call() returns a non-null SeasonStats with the correct season label")
    void call_returnsSeasonStatsWithCorrectLabel() throws Exception {
        // Arrange
        SeasonAnalyzer analyzer = new SeasonAnalyzer(
                "2024/2025", 42L, 10,
                new ConcurrentLinkedQueue<>(),
                new ConcurrentHashMap<>(),
                new AtomicInteger()
        );

        // Act
        SeasonStats result = analyzer.call();

        // Assert
        assertNotNull(result, "call() must return a non-null SeasonStats");
        assertEquals("2024/2025", result.getSeason(),
                "Season label must match the value passed to the constructor");
    }

    /**
     * Verifies that {@code call()} populates the {@code teamPoints} map with
     * at least one entry after processing matches.
     *
     * @throws Exception if the callable is interrupted
     */
    @Test
    @DisplayName("call() populates teamPoints map with at least one team entry")
    void call_populatesTeamPointsMap() throws Exception {
        // Arrange
        SeasonAnalyzer analyzer = new SeasonAnalyzer(
                "2020/2021", 99L, 20,
                new ConcurrentLinkedQueue<>(),
                new ConcurrentHashMap<>(),
                new AtomicInteger()
        );

        // Act
        SeasonStats result = analyzer.call();

        // Assert
        assertFalse(result.getTeamPoints().isEmpty(),
                "teamPoints map must contain at least one team after processing matches");
    }

    // ════════════════════════════════════════════════════════════════════════
    // Shared high-scoring queue
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that high-scoring matches (total goals >= 5) are added to the
     * shared {@link ConcurrentLinkedQueue}.
     *
     * <p>With 200 generated matches, the probability of zero high-scoring
     * matches is negligible for any sensible seed.</p>
     *
     * @throws Exception if the callable is interrupted
     */
    @Test
    @DisplayName("call() adds high-scoring matches (>= 5 goals) to shared queue")
    void call_highScoringMatchesAddedToSharedQueue() throws Exception {
        // Arrange
        ConcurrentLinkedQueue<String> highScoringQueue = new ConcurrentLinkedQueue<>();
        SeasonAnalyzer analyzer = new SeasonAnalyzer(
                "2022/2023", 12345L, 200,
                highScoringQueue,
                new ConcurrentHashMap<>(),
                new AtomicInteger()
        );

        // Act
        analyzer.call();

        // Assert
        assertFalse(highScoringQueue.isEmpty(),
                "At least one high-scoring match must have been added to the shared queue");
    }

    /**
     * Verifies that each entry in the high-scoring queue contains the season
     * label, confirming the format is correct.
     *
     * @throws Exception if the callable is interrupted
     */
    @Test
    @DisplayName("call() high-scoring queue entries contain the season label")
    void call_highScoringQueueEntriesContainSeasonLabel() throws Exception {
        // Arrange
        ConcurrentLinkedQueue<String> highScoringQueue = new ConcurrentLinkedQueue<>();
        String season = "2023/2024";
        SeasonAnalyzer analyzer = new SeasonAnalyzer(
                season, 77777L, 100,
                highScoringQueue,
                new ConcurrentHashMap<>(),
                new AtomicInteger()
        );

        // Act
        analyzer.call();

        // Assert — every entry must start with the season label
        highScoringQueue.forEach(entry ->
                assertTrue(entry.startsWith(season),
                        "Each high-scoring entry must start with the season label"));
    }

    // ════════════════════════════════════════════════════════════════════════
    // Shared fouls map
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that team foul counts are merged into the shared
     * {@link ConcurrentHashMap} during analysis.
     *
     * @throws Exception if the callable is interrupted
     */
    @Test
    @DisplayName("call() merges team fouls into the shared globalTeamFouls map")
    void call_mergesTeamFoulsIntoSharedMap() throws Exception {
        // Arrange
        ConcurrentHashMap<String, Integer> foulsMap = new ConcurrentHashMap<>();
        SeasonAnalyzer analyzer = new SeasonAnalyzer(
                "2021/2022", 55L, 50,
                new ConcurrentLinkedQueue<>(),
                foulsMap,
                new AtomicInteger()
        );

        // Act
        analyzer.call();

        // Assert
        assertFalse(foulsMap.isEmpty(),
                "At least one team entry must be present in the global fouls map");
        foulsMap.values().forEach(fouls ->
                assertTrue(fouls > 0, "Each team's foul count must be positive"));
    }

    // ════════════════════════════════════════════════════════════════════════
    // Reproducibility (determinism)
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that two {@link SeasonAnalyzer} instances initialised with the
     * same seed produce identical {@code teamPoints} maps.
     *
     * <p>Reproducibility is a key design property — it ensures that sequential
     * and parallel runs produce equivalent results.</p>
     *
     * @throws Exception if either callable is interrupted
     */
    @Test
    @DisplayName("call() is deterministic — same seed produces identical teamPoints maps")
    void call_sameSeed_producesIdenticalTeamPointsMaps() throws Exception {
        // Arrange
        long seed = 42L;
        SeasonAnalyzer a1 = new SeasonAnalyzer(
                "2019/2020", seed, 30,
                new ConcurrentLinkedQueue<>(),
                new ConcurrentHashMap<>(),
                new AtomicInteger()
        );
        SeasonAnalyzer a2 = new SeasonAnalyzer(
                "2019/2020", seed, 30,
                new ConcurrentLinkedQueue<>(),
                new ConcurrentHashMap<>(),
                new AtomicInteger()
        );

        // Act
        SeasonStats r1 = a1.call();
        SeasonStats r2 = a2.call();

        // Assert
        assertEquals(r1.getTeamPoints(), r2.getTeamPoints(),
                "Identical seeds must produce identical teamPoints maps");
    }
}