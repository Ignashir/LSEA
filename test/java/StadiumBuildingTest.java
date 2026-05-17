package org.example.building;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the domain model classes {@link Stadium}, {@link Address},
 * and the {@link Building} hierarchy.
 *
 * <p>These tests exercise the business logic embedded in the model layer:
 * equality semantics, deep-clone correctness, comparability, and
 * the static {@code totalBuildings} counter.</p>
 */
class StadiumBuildingTest {

    /** A reusable {@link Address} fixture. */
    private Address londonAddress;

    /** A reusable {@link Stadium} fixture. */
    private Stadium wembley;

    /**
     * Creates fresh fixtures before every test to guarantee isolation.
     * Note: the {@code totalBuildings} counter is intentionally not reset
     * between tests because it is a static JVM-wide state; individual tests
     * that care about its value use a relative assertion instead.
     */
    @BeforeEach
    void setUp() {
        londonAddress = new Address("London", "Wembley Way");
        wembley = new Stadium("Wembley Stadium", londonAddress, "England National Team", 90_000);
    }

    // ════════════════════════════════════════════════════════════════════════
    // Address
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that two {@link Address} objects with identical city and street
     * are considered equal.
     */
    @Test
    @DisplayName("Address.equals() returns true for two addresses with same city and street")
    void address_equals_sameFields_returnsTrue() {
        // Arrange
        Address a1 = new Address("London", "Wembley Way");
        Address a2 = new Address("London", "Wembley Way");

        // Assert
        assertEquals(a1, a2, "Addresses with same city and street must be equal");
    }

    /**
     * Verifies that two {@link Address} objects with different cities are not
     * considered equal.
     */
    @Test
    @DisplayName("Address.equals() returns false for different cities")
    void address_equals_differentCity_returnsFalse() {
        // Arrange
        Address a1 = new Address("London", "Wembley Way");
        Address a2 = new Address("Manchester", "Wembley Way");

        // Assert
        assertNotEquals(a1, a2);
    }

    /**
     * Verifies that {@link Address#clone()} produces a deep copy — mutating
     * the clone does not affect the original.
     */
    @Test
    @DisplayName("Address.clone() returns a deep copy — mutating clone does not affect original")
    void address_clone_mutatingCloneDoesNotAffectOriginal() {
        // Arrange
        Address original = new Address("London", "Wembley Way");
        Address clone    = original.clone();

        // Act
        clone.setCity("Manchester");

        // Assert
        assertEquals("London", original.getCity(),
                "Original city must remain 'London' after mutating the clone");
        assertEquals("Manchester", clone.getCity());
    }

    /**
     * Verifies that {@link Address#toString()} contains both city and street.
     */
    @Test
    @DisplayName("Address.toString() contains city and street")
    void address_toString_containsCityAndStreet() {
        // Arrange
        Address address = new Address("London", "Wembley Way");

        // Act
        String repr = address.toString();

        // Assert
        assertTrue(repr.contains("London"),     "toString() must contain city");
        assertTrue(repr.contains("Wembley Way"),"toString() must contain street");
    }

    // ════════════════════════════════════════════════════════════════════════
    // Stadium — equality
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that two {@link Stadium} instances with identical field values
     * are considered equal.
     */
    @Test
    @DisplayName("Stadium.equals() returns true for two stadiums with identical fields")
    void stadium_equals_identicalFields_returnsTrue() {
        // Arrange
        Address addr = new Address("London", "Wembley Way");
        Stadium s1 = new Stadium("Wembley Stadium", addr, "England National Team", 90_000);
        Stadium s2 = new Stadium("Wembley Stadium", addr, "England National Team", 90_000);

        // Assert
        assertEquals(s1, s2);
    }

    /**
     * Verifies that two {@link Stadium} instances with different names are not
     * equal.
     */
    @Test
    @DisplayName("Stadium.equals() returns false when names differ")
    void stadium_equals_differentName_returnsFalse() {
        // Arrange
        Address addr = new Address("London", "Wembley Way");
        Stadium s1 = new Stadium("Wembley Stadium",  addr, "England National Team", 90_000);
        Stadium s2 = new Stadium("Old Trafford",     addr, "England National Team", 90_000);

        // Assert
        assertNotEquals(s1, s2);
    }

    /**
     * Verifies that two equal {@link Stadium} objects produce the same
     * {@code hashCode()} value (contract: equals implies same hash).
     */
    @Test
    @DisplayName("Stadium.hashCode() is consistent with equals()")
    void stadium_hashCode_equalObjectsHaveSameHash() {
        // Arrange
        Address addr1 = new Address("London", "Wembley Way");
        Address addr2 = new Address("London", "Wembley Way");
        Stadium s1 = new Stadium("Wembley Stadium", addr1, "England National Team", 90_000);
        Stadium s2 = new Stadium("Wembley Stadium", addr2, "England National Team", 90_000);

        // Assert
        assertEquals(s1.hashCode(), s2.hashCode(),
                "Equal stadiums must have the same hashCode");
    }

    // ════════════════════════════════════════════════════════════════════════
    // Stadium — clone (deep copy)
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that {@link Stadium#clone()} performs a deep copy of the address
     * — mutating the clone's city does not affect the original.
     */
    @Test
    @DisplayName("Stadium.clone() deep-copies address — mutating clone city leaves original unchanged")
    void stadium_clone_deepCopiesAddress() {
        // Arrange
        Stadium cloned = wembley.clone();

        // Act
        cloned.getAddress().setCity("Manchester");

        // Assert
        assertEquals("London", wembley.getAddress().getCity(),
                "Original stadium city must not change after mutating the clone");
        assertEquals("Manchester", cloned.getAddress().getCity());
    }

    /**
     * Verifies that {@link Stadium#clone()} copies the {@code name} field
     * independently so renaming the clone does not affect the original.
     */
    @Test
    @DisplayName("Stadium.clone() name is independent — renaming clone does not change original")
    void stadium_clone_nameIsIndependent() {
        // Arrange
        Stadium cloned = wembley.clone();

        // Act
        cloned.setName("Old Trafford");

        // Assert
        assertEquals("Wembley Stadium", wembley.getName(),
                "Original name must remain unchanged after renaming the clone");
    }

    // ════════════════════════════════════════════════════════════════════════
    // Stadium — compareTo (Comparable)
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that {@link Stadium#compareTo(Building)} returns a negative value
     * when the current stadium's name comes before the other's lexicographically.
     */
    @Test
    @DisplayName("Stadium.compareTo() returns negative when this name is lexicographically before other")
    void stadium_compareTo_nameBeforeOther_returnsNegative() {
        // Arrange
        Stadium anfield = new Stadium("Anfield", new Address("Liverpool", "Anfield Road"),
                "Liverpool FC", 61_276);

        // Assert (Anfield < Wembley lexicographically)
        assertTrue(anfield.compareTo(wembley) < 0,
                "Anfield must compare less than Wembley");
    }

    /**
     * Verifies that {@link Stadium#compareTo(Building)} returns 0 for two
     * stadiums with the same name.
     */
    @Test
    @DisplayName("Stadium.compareTo() returns 0 for same name")
    void stadium_compareTo_sameName_returnsZero() {
        // Arrange
        Stadium wembley2 = new Stadium("Wembley Stadium", new Address("London", "Olympic Way"),
                "FA", 80_000);

        // Assert
        assertEquals(0, wembley.compareTo(wembley2));
    }

    // ════════════════════════════════════════════════════════════════════════
    // Stadium — toString / hostEvent output
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that {@link Stadium#toString()} contains the stadium name,
     * home team, and capacity.
     */
    @Test
    @DisplayName("Stadium.toString() contains name, homeTeam and capacity")
    void stadium_toString_containsNameTeamAndCapacity() {
        // Act
        String repr = wembley.toString();

        // Assert
        assertTrue(repr.contains("Wembley Stadium"),    "toString must contain stadium name");
        assertTrue(repr.contains("England National Team"), "toString must contain home team");
        assertTrue(repr.contains("90000"),              "toString must contain capacity");
    }

    // ════════════════════════════════════════════════════════════════════════
    // Building — static counter
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that creating a new {@link Stadium} increments the global
     * {@code totalBuildings} counter.
     */
    @Test
    @DisplayName("Creating a new Stadium increments Building.totalBuildings")
    void building_totalBuildings_incrementsOnConstruction() {
        // Arrange
        int before = Building.getTotalBuildings();

        // Act
        new Stadium("New Arena", new Address("City", "Street 1"), "Test FC", 50_000);

        // Assert
        assertEquals(before + 1, Building.getTotalBuildings(),
                "totalBuildings must increase by 1 after creating a Stadium");
    }
}