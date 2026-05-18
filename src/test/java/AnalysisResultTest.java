package org.example.analysis;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link AnalysisResult}.
 *
 * <p>{@link AnalysisResult} is an immutable value container.  These tests verify
 * that all four fields are stored and retrieved correctly through their getters,
 * and that the constructor rejects {@code null}-like misuse gracefully when the
 * caller passes well-formed arguments.</p>
 *
 * <p>No mocks are required because the class has no external dependencies.</p>
 */
class AnalysisResultTest {

    // ── Fixtures ──────────────────────────────────────────────────────────────

    /** Sample {@link SeasonStats} used to populate the result. */
    private SeasonStats sampleStats;

    /** Shared high-scoring match queue with one pre-populated entry. */
    private ConcurrentLinkedQueue<String> highScoring;

    /** Shared foul map with one pre-populated entry. */
    private ConcurrentHashMap<String, Integer> fouls;

    /**
     * Sets up fresh fixture objects before every test.
     */
    @BeforeEach
    void setUp() {
        sampleStats = new SeasonStats("2024/2025");
        sampleStats.addMatchResult("Arsenal", "Chelsea", 2, 1, 1, 2, 0, 0, 10, 12);

        highScoring = new ConcurrentLinkedQueue<>();
        highScoring.add("2024/2025 | Arsenal 3-2 Chelsea");

        fouls = new ConcurrentHashMap<>();
        fouls.put("Arsenal", 45);
    }

    // ════════════════════════════════════════════════════════════════════════
    // Constructor / getters
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that {@code getSeasonStats()} returns the list supplied to the
     * constructor.
     */
    @Test
    @DisplayName("getSeasonStats() returns the list supplied to the constructor")
    void getSeasonStats_returnsConstructorArgument() {
        // Arrange
        List<SeasonStats> statsList = List.of(sampleStats);
        AnalysisResult result = new AnalysisResult(statsList, highScoring, fouls, 150L);

        // Act & Assert
        assertEquals(statsList, result.getSeasonStats(),
                "getSeasonStats() must return the exact list passed at construction");
    }

    /**
     * Verifies that {@code getHighScoringMatches()} returns the queue supplied
     * to the constructor.
     */
    @Test
    @DisplayName("getHighScoringMatches() returns the queue supplied to the constructor")
    void getHighScoringMatches_returnsConstructorArgument() {
        // Arrange
        AnalysisResult result = new AnalysisResult(List.of(sampleStats), highScoring, fouls, 100L);

        // Act & Assert
        assertSame(highScoring, result.getHighScoringMatches(),
                "getHighScoringMatches() must return the same queue reference");
    }

    /**
     * Verifies that {@code getGlobalTeamFouls()} returns the map supplied to
     * the constructor.
     */
    @Test
    @DisplayName("getGlobalTeamFouls() returns the map supplied to the constructor")
    void getGlobalTeamFouls_returnsConstructorArgument() {
        // Arrange
        AnalysisResult result = new AnalysisResult(List.of(sampleStats), highScoring, fouls, 200L);

        // Act & Assert
        assertSame(fouls, result.getGlobalTeamFouls(),
                "getGlobalTeamFouls() must return the same map reference");
    }

    /**
     * Verifies that {@code getDurationMs()} returns the exact duration value
     * supplied to the constructor.
     */
    @Test
    @DisplayName("getDurationMs() returns the duration supplied to the constructor")
    void getDurationMs_returnsCorrectDuration() {
        // Arrange
        long expectedDuration = 314L;
        AnalysisResult result = new AnalysisResult(List.of(sampleStats), highScoring, fouls, expectedDuration);

        // Act & Assert
        assertEquals(expectedDuration, result.getDurationMs(),
                "getDurationMs() must return exactly the duration passed at construction");
    }

    /**
     * Verifies that a duration of zero is stored and retrieved correctly (edge case).
     */
    @Test
    @DisplayName("getDurationMs() handles zero duration correctly")
    void getDurationMs_zeroDuration_returnsZero() {
        // Arrange
        AnalysisResult result = new AnalysisResult(List.of(), new ConcurrentLinkedQueue<>(),
                new ConcurrentHashMap<>(), 0L);

        // Act & Assert
        assertEquals(0L, result.getDurationMs(), "Zero duration must be stored and returned as-is");
    }

    /**
     * Verifies that an empty season-stats list yields a result whose
     * {@code getSeasonStats()} is empty (no spurious entries added).
     */
    @Test
    @DisplayName("AnalysisResult with empty stats list returns empty list from getSeasonStats()")
    void getSeasonStats_emptyList_returnsEmptyList() {
        // Arrange
        AnalysisResult result = new AnalysisResult(List.of(), highScoring, fouls, 0L);

        // Act & Assert
        assertTrue(result.getSeasonStats().isEmpty(),
                "getSeasonStats() must return an empty list when constructed with one");
    }

    /**
     * Verifies that the content of the {@link ConcurrentHashMap} returned by
     * {@code getGlobalTeamFouls()} reflects the values placed there at construction.
     */
    @Test
    @DisplayName("getGlobalTeamFouls() content reflects the values inserted before construction")
    void getGlobalTeamFouls_contentReflectsInsertedValues() {
        // Arrange
        ConcurrentHashMap<String, Integer> map = new ConcurrentHashMap<>();
        map.put("Liverpool", 78);
        map.put("Everton", 55);
        AnalysisResult result = new AnalysisResult(List.of(), new ConcurrentLinkedQueue<>(), map, 10L);

        // Act & Assert
        assertEquals(78, result.getGlobalTeamFouls().get("Liverpool"));
        assertEquals(55, result.getGlobalTeamFouls().get("Everton"));
    }
}