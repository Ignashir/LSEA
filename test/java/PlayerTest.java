package org.example.person;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the {@link Player} domain class and its associated
 * {@link PlayerNumberComparator}.
 *
 * <p>These tests cover equality semantics, natural ordering (by name),
 * custom ordering (by jersey number), the Prototype pattern via
 * {@link Player#clone()}, and basic accessor correctness.</p>
 */
class PlayerTest {

    /** Fixture player: Robert Lewandowski, Forward, jersey 9. */
    private Player lewandowski;

    /** Fixture player: Leo Messi, Forward, jersey 10. */
    private Player messi;

    /** Fixture player: Wojciech Szczesny, Goalkeeper, jersey 1. */
    private Player szczesny;

    /**
     * Creates three distinct {@link Player} fixtures before every test.
     */
    @BeforeEach
    void setUp() {
        lewandowski = new Player("Robert Lewandowski", 35, 9,  "Forward");
        messi       = new Player("Leo Messi",          37, 10, "Forward");
        szczesny    = new Player("Wojciech Szczesny",  33, 1,  "Goalkeeper");
    }

    // ════════════════════════════════════════════════════════════════════════
    // equals() and hashCode()
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that two {@link Player} objects constructed with identical
     * field values are considered equal.
     */
    @Test
    @DisplayName("Player.equals() returns true for two players with identical fields")
    void player_equals_sameFields_returnsTrue() {
        Player copy = new Player("Robert Lewandowski", 35, 9, "Forward");
        assertEquals(lewandowski, copy);
    }

    /**
     * Verifies that a player is never equal to {@code null}.
     */
    @Test
    @DisplayName("Player.equals() returns false when compared to null")
    void player_equals_null_returnsFalse() {
        assertNotEquals(null, lewandowski);
    }

    /**
     * Verifies that two players with different jersey numbers are not equal.
     */
    @Test
    @DisplayName("Player.equals() returns false when jersey numbers differ")
    void player_equals_differentNumber_returnsFalse() {
        Player different = new Player("Robert Lewandowski", 35, 99, "Forward");
        assertNotEquals(lewandowski, different);
    }

    /**
     * Verifies that equal {@link Player} objects have the same {@code hashCode},
     * as required by the general contract of {@link Object#hashCode()}.
     */
    @Test
    @DisplayName("Player.hashCode() is consistent with equals()")
    void player_hashCode_equalPlayersHaveSameHash() {
        Player copy = new Player("Robert Lewandowski", 35, 9, "Forward");
        assertEquals(lewandowski.hashCode(), copy.hashCode());
    }

    // ════════════════════════════════════════════════════════════════════════
    // Comparable — natural ordering by name
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that {@link Collections#sort(List)} orders players alphabetically
     * by name (the natural order defined by {@link Player#compareTo(Player)}).
     */
    @Test
    @DisplayName("Collections.sort() orders players alphabetically by name")
    void player_naturalSort_alphabeticalByName() {
        List<Player> players = new ArrayList<>(List.of(szczesny, lewandowski, messi));
        Collections.sort(players);

        assertEquals("Leo Messi",          players.get(0).getName());
        assertEquals("Robert Lewandowski", players.get(1).getName());
        assertEquals("Wojciech Szczesny",  players.get(2).getName());
    }

    /**
     * Verifies that {@link Player#compareTo(Player)} returns 0 for two players
     * with identical names.
     */
    @Test
    @DisplayName("Player.compareTo() returns 0 for players with the same name")
    void player_compareTo_sameName_returnsZero() {
        Player copy = new Player("Robert Lewandowski", 30, 7, "Defender");
        assertEquals(0, lewandowski.compareTo(copy));
    }

    // ════════════════════════════════════════════════════════════════════════
    // PlayerNumberComparator — ordering by jersey number
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that {@link PlayerNumberComparator} orders players in ascending
     * order of jersey number.
     */
    @Test
    @DisplayName("PlayerNumberComparator sorts players ascending by jersey number")
    void playerNumberComparator_sortsByJerseyNumberAscending() {
        List<Player> players = new ArrayList<>(List.of(lewandowski, messi, szczesny));
        players.sort(new PlayerNumberComparator());

        assertEquals(1,  players.get(0).getNumber());
        assertEquals(9,  players.get(1).getNumber());
        assertEquals(10, players.get(2).getNumber());
    }

    /**
     * Verifies that {@link PlayerNumberComparator#compare(Player, Player)} returns
     * a negative integer when the first player's jersey number is smaller.
     */
    @Test
    @DisplayName("PlayerNumberComparator.compare() returns negative when first number is smaller")
    void playerNumberComparator_firstSmaller_returnsNegative() {
        assertTrue(new PlayerNumberComparator().compare(szczesny, lewandowski) < 0);
    }

    // ════════════════════════════════════════════════════════════════════════
    // clone() — Prototype pattern
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that {@link Player#clone()} produces a separate instance that
     * is equal by value to the original.
     */
    @Test
    @DisplayName("Player.clone() produces a distinct but equal-by-value copy")
    void player_clone_producesEqualButDistinctInstance() {
        Player clone = lewandowski.clone();

        assertNotSame(lewandowski, clone, "Clone must be a different object reference");
        assertEquals(lewandowski, clone,  "Clone must be value-equal to the original");
    }

    /**
     * Verifies that mutating the clone's jersey number does not affect the
     * original (shallow clone — primitives copied by value).
     */
    @Test
    @DisplayName("Player.clone() number mutation does not affect original")
    void player_clone_mutatingCloneNumberDoesNotAffectOriginal() {
        Player clone = lewandowski.clone();
        clone.setNumber(99);

        assertEquals(9,  lewandowski.getNumber(), "Original jersey must stay 9");
        assertEquals(99, clone.getNumber());
    }

    // ════════════════════════════════════════════════════════════════════════
    // toString()
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that {@link Player#toString()} contains name, number, and position.
     */
    @Test
    @DisplayName("Player.toString() contains name, jersey number and position")
    void player_toString_containsNameNumberAndPosition() {
        String repr = lewandowski.toString();

        assertTrue(repr.contains("Robert Lewandowski"));
        assertTrue(repr.contains("9"));
        assertTrue(repr.contains("Forward"));
    }

    // ════════════════════════════════════════════════════════════════════════
    // Setters / displayRole
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that {@code setPosition()} updates the position field correctly.
     */
    @Test
    @DisplayName("Player.setPosition() updates the position field")
    void player_setPosition_updatesField() {
        lewandowski.setPosition("Midfielder");
        assertEquals("Midfielder", lewandowski.getPosition());
    }

    /**
     * Verifies that {@code displayRole()} does not throw (smoke test).
     */
    @Test
    @DisplayName("Player.displayRole() executes without throwing an exception")
    void player_displayRole_doesNotThrow() {
        assertDoesNotThrow(() -> lewandowski.displayRole());
    }
}