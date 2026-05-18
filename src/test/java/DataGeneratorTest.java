package org.example.analysis;

import org.example.match.Match;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link DataGenerator}.
 *
 * <p>{@link DataGenerator} is a stateless utility class; no mocks are required.
 * Tests focus on the correctness of generated data shapes and the reproducibility
 * guarantee provided by deterministic seeds.</p>
 */
class DataGeneratorTest {

    // ════════════════════════════════════════════════════════════════════════
    // generateSeasonSeeds()
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that {@code generateSeasonSeeds()} returns exactly the requested
     * number of season entries.
     */
    @Test
    @DisplayName("generateSeasonSeeds() returns the exact number of requested seasons")
    void generateSeasonSeeds_tenSeasons_returnsTenEntries() {
        // Act
        Map<String, Long> seeds = DataGenerator.generateSeasonSeeds(10);

        // Assert
        assertEquals(10, seeds.size(), "Must generate exactly 10 season entries");
    }

    /**
     * Verifies that the season labels follow the "YYYY/YYYY+1" format
     * (e.g. "2000/2001") and that the starting year is 2000.
     */
    @Test
    @DisplayName("generateSeasonSeeds() season label starts at 2000/2001")
    void generateSeasonSeeds_firstSeasonLabel_is2000_2001() {
        // Act
        Map<String, Long> seeds = DataGenerator.generateSeasonSeeds(5);

        // Assert
        assertTrue(seeds.containsKey("2000/2001"),
                "First season label must be '2000/2001'");
    }

    /**
     * Verifies that requesting zero seasons produces an empty map rather than
     * throwing an exception.
     */
    @Test
    @DisplayName("generateSeasonSeeds() returns empty map when numberOfSeasons is zero")
    void generateSeasonSeeds_zeroSeasons_returnsEmptyMap() {
        // Act
        Map<String, Long> seeds = DataGenerator.generateSeasonSeeds(0);

        // Assert
        assertTrue(seeds.isEmpty(), "Map must be empty for zero requested seasons");
    }

    /**
     * Verifies that all generated seeds are non-null (the map values are long
     * primitives boxed into Long; none should be null).
     */
    @Test
    @DisplayName("generateSeasonSeeds() all seed values are non-null")
    void generateSeasonSeeds_allSeedValuesAreNonNull() {
        // Act
        Map<String, Long> seeds = DataGenerator.generateSeasonSeeds(5);

        // Assert
        seeds.values().forEach(seed ->
                assertNotNull(seed, "Each seed value must be non-null"));
    }

    /**
     * Verifies that calling {@code generateSeasonSeeds()} twice with the same
     * implicit seed (42) produces the same map of seeds — i.e. the generator
     * is deterministic.
     */
    @Test
    @DisplayName("generateSeasonSeeds() is deterministic — two calls produce equal maps")
    void generateSeasonSeeds_calledTwice_producesSameSeeds() {
        // Act
        Map<String, Long> first  = DataGenerator.generateSeasonSeeds(5);
        Map<String, Long> second = DataGenerator.generateSeasonSeeds(5);

        // Assert
        assertEquals(first, second, "Two invocations must produce identical seed maps");
    }

    // ════════════════════════════════════════════════════════════════════════
    // generateMatch()
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that {@code generateMatch()} returns a non-null {@link Match}
     * object.
     */
    @Test
    @DisplayName("generateMatch() returns a non-null Match object")
    void generateMatch_returnsNonNullMatch() {
        // Arrange
        Random rng = new Random(42L);

        // Act
        Match match = DataGenerator.generateMatch(rng, 0);

        // Assert
        assertNotNull(match, "generateMatch() must never return null");
    }

    /**
     * Verifies that the host and guest teams in a generated match are never the
     * same team (a team cannot play against itself).
     */
    @Test
    @DisplayName("generateMatch() host and guest teams are always different")
    void generateMatch_hostAndGuestAreAlwaysDifferentTeams() {
        // Arrange
        Random rng = new Random(123L);

        // Act
        Match match = DataGenerator.generateMatch(rng, 5);

        // Assert
        assertNotEquals(match.getHost(), match.getGuest(),
                "A team must not play against itself");
    }

    /**
     * Verifies that goal counts in a generated match fall in the valid range [0, 6].
     */
    @Test
    @DisplayName("generateMatch() host and guest points are within [0, 6]")
    void generateMatch_goalsAreWithinValidRange() {
        // Arrange
        Random rng = new Random(7L);

        // Act
        Match match = DataGenerator.generateMatch(rng, 3);

        // Assert
        assertTrue(match.getHostPoints() >= 0 && match.getHostPoints() <= 6,
                "Host goals must be in [0, 6]");
        assertTrue(match.getGuestPoints() >= 0 && match.getGuestPoints() <= 6,
                "Guest goals must be in [0, 6]");
    }

    /**
     * Verifies that fouls in a generated match are within the expected range.
     * The generator uses {@code rng.nextInt(20) + 5}, so the range is [5, 24].
     */
    @Test
    @DisplayName("generateMatch() fouls are within expected range [5, 24]")
    void generateMatch_foulsAreWithinExpectedRange() {
        // Arrange
        Random rng = new Random(99L);

        // Act
        Match match = DataGenerator.generateMatch(rng, 10);

        // Assert
        assertTrue(match.getHostFouls()  >= 5 && match.getHostFouls()  <= 24,
                "Host fouls must be in [5, 24]");
        assertTrue(match.getGuestFouls() >= 5 && match.getGuestFouls() <= 24,
                "Guest fouls must be in [5, 24]");
    }

    /**
     * Verifies that the match name equals "MD{index+1}", confirming the
     * match-day naming convention.
     */
    @Test
    @DisplayName("generateMatch() match name follows 'MD{index+1}' pattern")
    void generateMatch_matchNameFollowsMatchdayPattern() {
        // Arrange
        Random rng = new Random(1L);

        // Act
        Match match = DataGenerator.generateMatch(rng, 4); // index 4 → "MD5"

        // Assert
        assertEquals("MD5", match.getName(),
                "Match name must be 'MD{index+1}'");
    }

    /**
     * Verifies that the same seed produces identical match data — important
     * for reproducible analysis results across sequential and parallel runs.
     */
    @Test
    @DisplayName("generateMatch() is reproducible — same seed and index yield identical match")
    void generateMatch_sameSeedAndIndex_producesIdenticalMatch() {
        // Arrange
        Random rng1 = new Random(42L);
        Random rng2 = new Random(42L);

        // Act
        Match m1 = DataGenerator.generateMatch(rng1, 0);
        Match m2 = DataGenerator.generateMatch(rng2, 0);

        // Assert
        assertEquals(m1.getHost(),       m2.getHost());
        assertEquals(m1.getGuest(),      m2.getGuest());
        assertEquals(m1.getHostPoints(), m2.getHostPoints());
        assertEquals(m1.getGuestPoints(),m2.getGuestPoints());
    }
}