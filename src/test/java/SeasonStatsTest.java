package org.example.analysis;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link SeasonStats}.
 *
 * <p>{@link SeasonStats} is a pure in-memory business class with no external
 * dependencies, so no mocks are required.  Tests validate the point-allocation
 * logic (win/draw/loss) and the accumulation of goals, cards, and fouls.</p>
 *
 * <p>All tests follow the <b>Arrange – Act – Assert</b> pattern.</p>
 */
class SeasonStatsTest {

    /** The {@link SeasonStats} instance recreated fresh for each test. */
    private SeasonStats stats;

    /**
     * Initialises a fresh {@link SeasonStats} for the 2024/2025 season
     * before every test to guarantee test isolation.
     */
    @BeforeEach
    void setUp() {
        stats = new SeasonStats("2024/2025");
    }

    // ════════════════════════════════════════════════════════════════════════
    // Constructor / basic accessors
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that the season label passed to the constructor is stored
     * correctly and returned by {@code getSeason()}.
     */
    @Test
    @DisplayName("getSeason() returns the season label supplied to the constructor")
    void getSeason_returnsCorrectSeasonLabel() {
        // Assert (Arrange + Act done in setUp)
        assertEquals("2024/2025", stats.getSeason());
    }

    /**
     * Verifies that all maps are empty before any match result is added.
     */
    @Test
    @DisplayName("All stat maps are empty before any match result is added")
    void initialState_allMapsAreEmpty() {
        assertTrue(stats.getTeamPoints().isEmpty());
        assertTrue(stats.getTeamGoalsScored().isEmpty());
        assertTrue(stats.getTeamGoalsConceded().isEmpty());
        assertTrue(stats.getTeamYellowCards().isEmpty());
        assertTrue(stats.getTeamRedCards().isEmpty());
        assertTrue(stats.getTeamFouls().isEmpty());
    }

    // ════════════════════════════════════════════════════════════════════════
    // addMatchResult() — points allocation
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that the host team receives 3 points when it scores more goals
     * than the guest, and the guest receives 0 points.
     */
    @Test
    @DisplayName("addMatchResult() awards 3 points to the winning host team")
    void addMatchResult_hostWins_hostGetsThreePointsGuestGetsZero() {
        // Arrange
        // (stats created in setUp)

        // Act
        stats.addMatchResult("Arsenal", "Chelsea", 3, 1, 2, 1, 0, 0, 10, 8);

        // Assert
        assertEquals(3, stats.getTeamPoints().get("Arsenal"), "Host (winner) must have 3 points");
        assertEquals(0, stats.getTeamPoints().get("Chelsea"), "Guest (loser) must have 0 points");
    }

    /**
     * Verifies that the guest team receives 3 points and the host receives 0
     * when the guest scores more goals.
     */
    @Test
    @DisplayName("addMatchResult() awards 3 points to the winning guest team")
    void addMatchResult_guestWins_guestGetsThreePointsHostGetsZero() {
        // Act
        stats.addMatchResult("Arsenal", "Chelsea", 0, 2, 1, 0, 0, 0, 12, 9);

        // Assert
        assertEquals(3, stats.getTeamPoints().get("Chelsea"), "Guest (winner) must have 3 points");
        assertEquals(0, stats.getTeamPoints().get("Arsenal"), "Host (loser) must have 0 points");
    }

    /**
     * Verifies that both teams receive exactly 1 point each when the match
     * ends in a draw.
     */
    @Test
    @DisplayName("addMatchResult() awards 1 point each on a draw")
    void addMatchResult_draw_bothTeamsGetOnePoint() {
        // Act
        stats.addMatchResult("Liverpool", "Manchester City", 2, 2, 3, 2, 0, 0, 11, 11);

        // Assert
        assertEquals(1, stats.getTeamPoints().get("Liverpool"), "Host must have 1 point on draw");
        assertEquals(1, stats.getTeamPoints().get("Manchester City"), "Guest must have 1 point on draw");
    }

    // ════════════════════════════════════════════════════════════════════════
    // addMatchResult() — goals
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that goals scored are accumulated in {@code teamGoalsScored}
     * correctly after a single match.
     */
    @Test
    @DisplayName("addMatchResult() correctly accumulates goals scored for both teams")
    void addMatchResult_singleMatch_goalsAccumulatedCorrectly() {
        // Act
        stats.addMatchResult("Arsenal", "Chelsea", 3, 1, 0, 0, 0, 0, 10, 8);

        // Assert
        assertEquals(3, stats.getTeamGoalsScored().get("Arsenal"), "Arsenal must have 3 goals scored");
        assertEquals(1, stats.getTeamGoalsScored().get("Chelsea"), "Chelsea must have 1 goal scored");
    }

    /**
     * Verifies that goals conceded are accumulated correctly — each team's
     * goals conceded equals the opponent's goals scored.
     */
    @Test
    @DisplayName("addMatchResult() correctly accumulates goals conceded for both teams")
    void addMatchResult_singleMatch_goalsConcededAreOpponentsGoalsScored() {
        // Act
        stats.addMatchResult("Arsenal", "Chelsea", 3, 1, 0, 0, 0, 0, 10, 8);

        // Assert
        assertEquals(1, stats.getTeamGoalsConceded().get("Arsenal"),
                "Arsenal must have conceded 1 goal (Chelsea scored 1)");
        assertEquals(3, stats.getTeamGoalsConceded().get("Chelsea"),
                "Chelsea must have conceded 3 goals (Arsenal scored 3)");
    }

    /**
     * Verifies that goals are correctly summed across multiple matches
     * for the same team.
     */
    @Test
    @DisplayName("addMatchResult() accumulates goals across multiple matches for the same team")
    void addMatchResult_twoMatches_goalsTotalledAcrossMatches() {
        // Act
        stats.addMatchResult("Arsenal", "Chelsea", 2, 0, 0, 0, 0, 0, 8, 7);
        stats.addMatchResult("Arsenal", "Liverpool", 1, 3, 0, 0, 0, 0, 9, 11);

        // Assert
        assertEquals(3, stats.getTeamGoalsScored().get("Arsenal"),
                "Arsenal scored 2+1 = 3 goals across two matches");
    }

    // ════════════════════════════════════════════════════════════════════════
    // addMatchResult() — cards and fouls
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that yellow cards are accumulated correctly in
     * {@code teamYellowCards} for both teams.
     */
    @Test
    @DisplayName("addMatchResult() correctly accumulates yellow cards for both teams")
    void addMatchResult_yellowCardsAccumulatedCorrectly() {
        // Act
        stats.addMatchResult("Arsenal", "Chelsea", 1, 1, 3, 2, 0, 0, 10, 9);

        // Assert
        assertEquals(3, stats.getTeamYellowCards().get("Arsenal"));
        assertEquals(2, stats.getTeamYellowCards().get("Chelsea"));
    }

    /**
     * Verifies that red cards are stored correctly in {@code teamRedCards}.
     */
    @Test
    @DisplayName("addMatchResult() correctly accumulates red cards for both teams")
    void addMatchResult_redCardsAccumulatedCorrectly() {
        // Act
        stats.addMatchResult("Arsenal", "Chelsea", 1, 0, 0, 0, 1, 2, 10, 9);

        // Assert
        assertEquals(1, stats.getTeamRedCards().get("Arsenal"));
        assertEquals(2, stats.getTeamRedCards().get("Chelsea"));
    }

    /**
     * Verifies that fouls are accumulated correctly in {@code teamFouls}
     * for both teams.
     */
    @Test
    @DisplayName("addMatchResult() correctly accumulates fouls for both teams")
    void addMatchResult_foulsAccumulatedCorrectly() {
        // Act
        stats.addMatchResult("Arsenal", "Chelsea", 1, 1, 0, 0, 0, 0, 14, 11);

        // Assert
        assertEquals(14, stats.getTeamFouls().get("Arsenal"));
        assertEquals(11, stats.getTeamFouls().get("Chelsea"));
    }

    // ════════════════════════════════════════════════════════════════════════
    // Cumulative points across multiple matches
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that points are correctly accumulated across three matches
     * (win + draw + loss scenario for the same team).
     */
    @Test
    @DisplayName("addMatchResult() accumulates points correctly across win, draw and loss")
    void addMatchResult_threeMatchesWinDrawLoss_correctCumulativePoints() {
        // Act — Arsenal: win (3 pts) + draw (1 pt) + loss (0 pts) = 4 pts
        stats.addMatchResult("Arsenal", "Chelsea",        2, 0, 0, 0, 0, 0, 10, 8); // win
        stats.addMatchResult("Arsenal", "Liverpool",      1, 1, 0, 0, 0, 0, 9, 10); // draw
        stats.addMatchResult("Arsenal", "Manchester City",0, 3, 0, 0, 0, 0, 8, 12); // loss

        // Assert
        assertEquals(4, stats.getTeamPoints().get("Arsenal"),
                "Arsenal must have 3 + 1 + 0 = 4 points");
    }

    // ════════════════════════════════════════════════════════════════════════
    // toString()
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that {@code toString()} contains the season label and the team
     * count, which aids in readable log output.
     */
    @Test
    @DisplayName("toString() includes season label and team count")
    void toString_containsSeasonLabelAndTeamCount() {
        stats.addMatchResult("Arsenal", "Chelsea", 1, 0, 0, 0, 0, 0, 10, 9);

        String representation = stats.toString();

        assertTrue(representation.contains("2024/2025"), "toString() must contain the season label");
        assertTrue(representation.contains("2"), "toString() must reflect two teams");
    }
}