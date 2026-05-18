package org.example.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the {@link PlayerEntity} JPA entity.
 *
 * <p>Covers field accessors (Lombok {@code @Data}), the builder, equality
 * (id-only via {@code @EqualsAndHashCode.Include}), hash-code consistency,
 * and the bidirectional Many-to-Many relationship maintenance methods on
 * {@link TeamEntity}.  No database or mock is required.</p>
 *
 * <p>Tests follow the <b>Arrange – Act – Assert</b> pattern.</p>
 */
class PlayerEntityTest {

    /** Primary fixture — Robert Lewandowski. */
    private PlayerEntity lewandowski;

    /** Secondary fixture — Marc-André ter Stegen. */
    private PlayerEntity terStegen;

    /**
     * Creates fresh player fixtures before every test.
     */
    @BeforeEach
    void setUp() {
        lewandowski = PlayerEntity.builder()
                .name("Robert Lewandowski")
                .age(35)
                .number(9)
                .position("Forward")
                .nationality("Polish")
                .teams(new ArrayList<>())
                .build();

        terStegen = PlayerEntity.builder()
                .name("Marc-André ter Stegen")
                .age(31)
                .number(1)
                .position("Goalkeeper")
                .nationality("German")
                .teams(new ArrayList<>())
                .build();
    }

    // ════════════════════════════════════════════════════════════════════════
    // Builder / accessors
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that all fields populated via the Lombok builder are accessible
     * through the generated getter methods.
     */
    @Test
    @DisplayName("Builder sets all fields and getters return correct values")
    void builder_setsAllFields_gettersReturnCorrectValues() {
        assertEquals("Robert Lewandowski", lewandowski.getName());
        assertEquals(35,       lewandowski.getAge());
        assertEquals(9,        lewandowski.getNumber());
        assertEquals("Forward", lewandowski.getPosition());
        assertEquals("Polish",  lewandowski.getNationality());
    }

    /**
     * Verifies that the no-args constructor (mandatory for JPA) produces an
     * entity whose {@code id} is {@code null} before persistence.
     */
    @Test
    @DisplayName("No-args constructor produces entity with null id")
    void noArgsConstructor_idIsNullBeforePersistence() {
        PlayerEntity player = new PlayerEntity();
        assertNull(player.getId(), "id must be null until the JPA provider assigns it");
    }

    /**
     * Verifies that {@code setNumber()} updates the jersey number field.
     */
    @Test
    @DisplayName("setNumber() updates the jersey number field")
    void setNumber_updatesJerseyNumber() {
        lewandowski.setNumber(99);
        assertEquals(99, lewandowski.getNumber());
    }

    /**
     * Verifies that {@code setPosition()} updates the playing position field.
     */
    @Test
    @DisplayName("setPosition() updates the playing position field")
    void setPosition_updatesPosition() {
        lewandowski.setPosition("Midfielder");
        assertEquals("Midfielder", lewandowski.getPosition());
    }

    /**
     * Verifies that {@code setAge()} updates the age field.
     */
    @Test
    @DisplayName("setAge() updates the player age")
    void setAge_updatesAge() {
        lewandowski.setAge(36);
        assertEquals(36, lewandowski.getAge());
    }

    /**
     * Verifies that {@code setNationality()} updates the nationality field.
     */
    @Test
    @DisplayName("setNationality() updates the nationality field")
    void setNationality_updatesNationality() {
        lewandowski.setNationality("German");
        assertEquals("German", lewandowski.getNationality());
    }

    /**
     * Verifies that the {@code teams} collection initialised by the builder is
     * empty by default (no team assignment at construction time).
     */
    @Test
    @DisplayName("teams list is empty when no team has been assigned")
    void teamsList_emptyByDefault() {
        assertTrue(lewandowski.getTeams().isEmpty(),
                "A freshly built player must not belong to any team");
    }

    // ════════════════════════════════════════════════════════════════════════
    // equals() and hashCode()
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that two {@link PlayerEntity} objects with the same {@code id}
     * are equal regardless of differing field values (id-only equality via
     * Lombok's {@code @EqualsAndHashCode.Include}).
     */
    @Test
    @DisplayName("equals() returns true for two players sharing the same id")
    void equals_sameId_returnsTrue() {
        PlayerEntity p1 = PlayerEntity.builder().name("Alice").number(7).build();
        PlayerEntity p2 = PlayerEntity.builder().name("Bob").number(11).build();
        p1.setId(10L);
        p2.setId(10L);

        assertEquals(p1, p2, "Players with the same id must be equal");
    }

    /**
     * Verifies that two players with different ids are not equal even if all
     * other fields match exactly.
     */
    @Test
    @DisplayName("equals() returns false when players have different ids")
    void equals_differentId_returnsFalse() {
        PlayerEntity p1 = PlayerEntity.builder().name("Robert Lewandowski").number(9).build();
        PlayerEntity p2 = PlayerEntity.builder().name("Robert Lewandowski").number(9).build();
        p1.setId(1L);
        p2.setId(2L);

        assertNotEquals(p1, p2, "Players with different ids must not be equal");
    }

    /**
     * Verifies that a player is equal to itself (reflexive equality contract).
     */
    @Test
    @DisplayName("equals() is reflexive — a player entity equals itself")
    void equals_reflexive_entityEqualsItself() {
        assertEquals(lewandowski, lewandowski);
    }

    /**
     * Verifies that equal player entities produce the same {@code hashCode}.
     */
    @Test
    @DisplayName("hashCode() is consistent with equals() — same id implies same hash")
    void hashCode_sameId_sameHash() {
        PlayerEntity p1 = PlayerEntity.builder().name("X").build();
        PlayerEntity p2 = PlayerEntity.builder().name("Y").build();
        p1.setId(3L);
        p2.setId(3L);

        assertEquals(p1.hashCode(), p2.hashCode(),
                "Players with the same id must have identical hash codes");
    }

    // ════════════════════════════════════════════════════════════════════════
    // Many-to-Many relationship with TeamEntity
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that calling {@link TeamEntity#addPlayer(PlayerEntity)} places
     * the player in the team's player list AND adds the team to the player's
     * teams list (bidirectional link maintenance).
     */
    @Test
    @DisplayName("TeamEntity.addPlayer() creates bidirectional link between team and player")
    void addPlayer_createsBidirectionalLink() {
        // Arrange
        TeamEntity barcelona = TeamEntity.builder()
                .name("FC Barcelona")
                .country("Spain")
                .foundedYear(1899)
                .players(new ArrayList<>())
                .build();

        // Act
        barcelona.addPlayer(lewandowski);

        // Assert — both sides of the relation are set
        assertTrue(barcelona.getPlayers().contains(lewandowski),
                "Team's player list must contain the added player");
        assertTrue(lewandowski.getTeams().contains(barcelona),
                "Player's teams list must contain the team after addPlayer()");
    }

    /**
     * Verifies that calling {@link TeamEntity#removePlayer(PlayerEntity)} removes
     * the player from the team's list AND removes the team from the player's
     * teams list (bidirectional removal).
     */
    @Test
    @DisplayName("TeamEntity.removePlayer() removes bidirectional link between team and player")
    void removePlayer_removesBidirectionalLink() {
        // Arrange
        TeamEntity barcelona = TeamEntity.builder()
                .name("FC Barcelona")
                .country("Spain")
                .foundedYear(1899)
                .players(new ArrayList<>())
                .build();
        barcelona.addPlayer(lewandowski);

        // Act
        barcelona.removePlayer(lewandowski);

        // Assert — both sides cleared
        assertFalse(barcelona.getPlayers().contains(lewandowski),
                "Team's player list must not contain the player after removePlayer()");
        assertFalse(lewandowski.getTeams().contains(barcelona),
                "Player's teams list must not contain the team after removePlayer()");
    }

    /**
     * Verifies that a player can belong to multiple teams simultaneously
     * (Many-to-Many cardinality).
     */
    @Test
    @DisplayName("A player can be registered in multiple teams simultaneously")
    void addPlayer_playerBelongsToMultipleTeams() {
        // Arrange
        TeamEntity barcelona = TeamEntity.builder()
                .name("FC Barcelona").country("Spain").foundedYear(1899)
                .players(new ArrayList<>()).build();
        TeamEntity nationalTeam = TeamEntity.builder()
                .name("Poland National Team").country("Poland").foundedYear(1919)
                .players(new ArrayList<>()).build();

        // Act
        barcelona.addPlayer(lewandowski);
        nationalTeam.addPlayer(lewandowski);

        // Assert
        assertEquals(2, lewandowski.getTeams().size(),
                "Player must belong to exactly two teams after being added to both");
    }

    // ════════════════════════════════════════════════════════════════════════
    // toString()
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that the Lombok-generated {@code toString()} contains the
     * player's name and position — the most useful fields for log readability.
     */
    @Test
    @DisplayName("toString() contains the player name and position")
    void toString_containsNameAndPosition() {
        String repr = lewandowski.toString();
        assertTrue(repr.contains("Robert Lewandowski"), "toString() must contain the player's name");
        assertTrue(repr.contains("Forward"),            "toString() must contain the player's position");
    }
}