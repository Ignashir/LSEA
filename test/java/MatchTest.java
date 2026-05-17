package org.example.match;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the {@link Match} domain class.
 *
 * <p>These tests verify field access, equality semantics, the
 * {@code toString()} representation, and the {@code hashCode()} contract.</p>
 */
class MatchTest {

    /** The primary {@link Match} fixture used across most tests. */
    private Match match;

    /**
     * Creates a fully-populated {@link Match} fixture before every test.
     */
    @BeforeEach
    void setUp() {
        match = new Match("UCL Round 1", "2024-09-17", "Camp Nou",
                "FC Barcelona", "Borussia Dortmund");
        match.setHostPoints(5);
        match.setGuestPoints(0);
        match.setHostFouls(7);
        match.setGuestFouls(10);
        match.setHostYellowCards(1);
        match.setGuestYellowCards(3);
        match.setHostRedCards(0);
        match.setGuestRedCards(1);
        match.setHostCorners(6);
        match.setGuestCorners(4);
    }

    // ════════════════════════════════════════════════════════════════════════
    // Constructor / basic accessors
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that all fields set via constructor and setters are returned
     * correctly by their corresponding getters.
     */
    @Test
    @DisplayName("Match getters return the values set by constructor and setters")
    void match_getters_returnCorrectValues() {
        assertEquals("UCL Round 1",       match.getName());
        assertEquals("2024-09-17",        match.getDate());
        assertEquals("Camp Nou",          match.getStadium());
        assertEquals("FC Barcelona",      match.getHost());
        assertEquals("Borussia Dortmund", match.getGuest());
        assertEquals(5,  match.getHostPoints());
        assertEquals(0,  match.getGuestPoints());
        assertEquals(7,  match.getHostFouls());
        assertEquals(10, match.getGuestFouls());
        assertEquals(1,  match.getHostYellowCards());
        assertEquals(3,  match.getGuestYellowCards());
        assertEquals(0,  match.getHostRedCards());
        assertEquals(1,  match.getGuestRedCards());
        assertEquals(6,  match.getHostCorners());
        assertEquals(4,  match.getGuestCorners());
    }

    // ════════════════════════════════════════════════════════════════════════
    // equals() and hashCode()
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that two {@link Match} objects constructed with identical
     * identity fields (name, date, stadium, host, guest) are considered equal.
     */
    @Test
    @DisplayName("Match.equals() returns true for matches with identical identity fields")
    void match_equals_sameIdentityFields_returnsTrue() {
        Match copy = new Match("UCL Round 1", "2024-09-17", "Camp Nou",
                "FC Barcelona", "Borussia Dortmund");
        copy.setHostPoints(3); // different stats — identity fields unchanged
        assertEquals(match, copy,
                "Matches with same name/date/stadium/teams must be equal regardless of stats");
    }

    /**
     * Verifies that two {@link Match} objects with different host teams are
     * not equal.
     */
    @Test
    @DisplayName("Match.equals() returns false when host teams differ")
    void match_equals_differentHost_returnsFalse() {
        Match other = new Match("UCL Round 1", "2024-09-17", "Camp Nou",
                "Real Madrid", "Borussia Dortmund");
        assertNotEquals(match, other);
    }

    /**
     * Verifies that two {@link Match} objects with different dates are not equal.
     */
    @Test
    @DisplayName("Match.equals() returns false when dates differ")
    void match_equals_differentDate_returnsFalse() {
        Match other = new Match("UCL Round 1", "2025-01-01", "Camp Nou",
                "FC Barcelona", "Borussia Dortmund");
        assertNotEquals(match, other);
    }

    /**
     * Verifies that equal {@link Match} objects produce the same {@code hashCode}.
     */
    @Test
    @DisplayName("Match.hashCode() is consistent with equals()")
    void match_hashCode_equalObjectsHaveSameHash() {
        Match copy = new Match("UCL Round 1", "2024-09-17", "Camp Nou",
                "FC Barcelona", "Borussia Dortmund");
        assertEquals(match.hashCode(), copy.hashCode());
    }

    // ════════════════════════════════════════════════════════════════════════
    // toString()
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that {@link Match#toString()} includes the host and guest team
     * names, enabling readable log output.
     */
    @Test
    @DisplayName("Match.toString() contains host and guest team names")
    void match_toString_containsHostAndGuestNames() {
        String repr = match.toString();

        assertTrue(repr.contains("FC Barcelona"),      "toString must contain host team");
        assertTrue(repr.contains("Borussia Dortmund"), "toString must contain guest team");
    }

    // ════════════════════════════════════════════════════════════════════════
    // Setters — mutable statistics
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that {@code setHostPoints()} updates the field and subsequent
     * calls to {@code getHostPoints()} reflect the new value.
     */
    @Test
    @DisplayName("Match.setHostPoints() updates the host goals field")
    void match_setHostPoints_updatesField() {
        match.setHostPoints(3);
        assertEquals(3, match.getHostPoints());
    }

    /**
     * Verifies that {@code setGuestPoints()} updates the guest goals field.
     */
    @Test
    @DisplayName("Match.setGuestPoints() updates the guest goals field")
    void match_setGuestPoints_updatesField() {
        match.setGuestPoints(2);
        assertEquals(2, match.getGuestPoints());
    }
}