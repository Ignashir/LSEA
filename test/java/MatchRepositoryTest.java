package org.example.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;
import org.example.entity.MatchEntity;
import org.example.util.JPAUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link MatchRepository}.
 *
 * <p>Each test method covers exactly one behaviour of the repository using
 * mocked JPA infrastructure (no real database required).
 * The <b>Arrange – Act – Assert</b> pattern is used throughout.</p>
 */
@ExtendWith(MockitoExtension.class)
class MatchRepositoryTest {

    // ── Mocks ────────────────────────────────────────────────────────────────

    /** Mock {@link EntityManager} — isolates tests from the real persistence unit. */
    @Mock
    private EntityManager entityManager;

    /** Mock {@link EntityTransaction} — verifies transactional behaviour. */
    @Mock
    private EntityTransaction transaction;

    /** Mock {@link TypedQuery} for queries that return {@link MatchEntity} objects. */
    @Mock
    private TypedQuery<MatchEntity> typedQuery;

    /** The repository under test. */
    private MatchRepository matchRepository;

    // ── Fixtures ─────────────────────────────────────────────────────────────

    /**
     * A reusable {@link MatchEntity} fixture.
     * The spy allows stubbing {@code getId()} to avoid relying on a DB sequence.
     */
    private MatchEntity sampleMatch;

    /**
     * Initialises the repository, the fixture entity, and wires the EM mock's
     * transaction before every test.
     */
    @BeforeEach
    void setUp() {
        matchRepository = new MatchRepository();

        sampleMatch = MatchEntity.builder()
                .name("UCL Group Stage — Round 1")
                .date("2024-09-17")
                .host("FC Barcelona")
                .guest("Borussia Dortmund")
                .hostPoints(5)
                .guestPoints(0)
                .hostFouls(7)
                .guestFouls(10)
                .hostYellowCards(1)
                .guestYellowCards(3)
                .build();

        sampleMatch = spy(sampleMatch);
        doReturn(1L).when(sampleMatch).getId();

        when(entityManager.getTransaction()).thenReturn(transaction);
    }

    // ════════════════════════════════════════════════════════════════════════
    // save()
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that {@code save()} persists the match entity and returns it.
     */
    @Test
    @DisplayName("save() persists a valid match and returns the managed entity")
    void save_validMatch_persistsAndReturnsEntity() {
        try (MockedStatic<JPAUtil> jpaUtilMock = mockStatic(JPAUtil.class)) {
            // Arrange
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);
            doNothing().when(entityManager).persist(any(MatchEntity.class));

            // Act
            MatchEntity result = matchRepository.save(sampleMatch);

            // Assert
            assertNotNull(result);
            assertEquals("FC Barcelona", result.getHost());
            verify(entityManager).persist(sampleMatch);
            verify(transaction).begin();
            verify(transaction).commit();
        }
    }

    /**
     * Verifies that {@code save()} rolls back the transaction and re-throws
     * when {@code persist()} throws a {@link RuntimeException}.
     */
    @Test
    @DisplayName("save() rolls back and rethrows when persist() throws RuntimeException")
    void save_persistThrows_rollsBackAndRethrows() {
        try (MockedStatic<JPAUtil> jpaUtilMock = mockStatic(JPAUtil.class)) {
            // Arrange
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);
            doThrow(new RuntimeException("FK constraint failed"))
                    .when(entityManager).persist(any(MatchEntity.class));

            // Act & Assert
            assertThrows(RuntimeException.class, () -> matchRepository.save(sampleMatch));
            verify(transaction).rollback();
            verify(transaction, never()).commit();
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // findById()
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that {@code findById()} returns a non-empty Optional when the
     * match exists.
     */
    @Test
    @DisplayName("findById() returns non-empty Optional for an existing match id")
    void findById_existingId_returnsNonEmptyOptional() {
        try (MockedStatic<JPAUtil> jpaUtilMock = mockStatic(JPAUtil.class)) {
            // Arrange
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);
            when(entityManager.find(MatchEntity.class, 1L)).thenReturn(sampleMatch);

            // Act
            Optional<MatchEntity> result = matchRepository.findById(1L);

            // Assert
            assertTrue(result.isPresent());
            assertEquals("FC Barcelona", result.get().getHost());
        }
    }

    /**
     * Verifies that {@code findById()} returns an empty Optional when the
     * match does not exist.
     */
    @Test
    @DisplayName("findById() returns empty Optional when match does not exist")
    void findById_nonExistingId_returnsEmptyOptional() {
        try (MockedStatic<JPAUtil> jpaUtilMock = mockStatic(JPAUtil.class)) {
            // Arrange
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);
            when(entityManager.find(MatchEntity.class, 999L)).thenReturn(null);

            // Act
            Optional<MatchEntity> result = matchRepository.findById(999L);

            // Assert
            assertFalse(result.isPresent());
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // findAll()
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that {@code findAll()} returns all matches from the JPQL result.
     */
    @Test
    @DisplayName("findAll() returns all matches from JPQL query")
    void findAll_returnsAllMatchesFromQuery() {
        try (MockedStatic<JPAUtil> jpaUtilMock = mockStatic(JPAUtil.class)) {
            // Arrange
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);
            when(entityManager.createQuery(anyString(), eq(MatchEntity.class))).thenReturn(typedQuery);
            when(typedQuery.getResultList()).thenReturn(List.of(sampleMatch));

            // Act
            List<MatchEntity> result = matchRepository.findAll();

            // Assert
            assertEquals(1, result.size());
            assertEquals("UCL Group Stage — Round 1", result.get(0).getName());
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // findByTeam()
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that {@code findByTeam()} returns matches in which the specified
     * team participated (either as host or guest).
     */
    @Test
    @DisplayName("findByTeam() returns matches involving the specified team")
    void findByTeam_teamParticipated_returnsMatchList() {
        try (MockedStatic<JPAUtil> jpaUtilMock = mockStatic(JPAUtil.class)) {
            // Arrange
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);
            when(entityManager.createQuery(anyString(), eq(MatchEntity.class))).thenReturn(typedQuery);
            when(typedQuery.setParameter(anyString(), any())).thenReturn(typedQuery);
            when(typedQuery.getResultList()).thenReturn(List.of(sampleMatch));

            // Act
            List<MatchEntity> result = matchRepository.findByTeam("FC Barcelona");

            // Assert
            assertFalse(result.isEmpty());
            assertTrue(
                    result.get(0).getHost().equals("FC Barcelona")
                            || result.get(0).getGuest().equals("FC Barcelona"),
                    "Returned match must involve FC Barcelona"
            );
            verify(typedQuery).setParameter("team", "FC Barcelona");
        }
    }

    /**
     * Verifies that {@code findByTeam()} returns an empty list when the team
     * has no matches recorded.
     */
    @Test
    @DisplayName("findByTeam() returns empty list when team has no matches")
    void findByTeam_noMatchesForTeam_returnsEmptyList() {
        try (MockedStatic<JPAUtil> jpaUtilMock = mockStatic(JPAUtil.class)) {
            // Arrange
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);
            when(entityManager.createQuery(anyString(), eq(MatchEntity.class))).thenReturn(typedQuery);
            when(typedQuery.setParameter(anyString(), any())).thenReturn(typedQuery);
            when(typedQuery.getResultList()).thenReturn(List.of());

            // Act
            List<MatchEntity> result = matchRepository.findByTeam("Unknown FC");

            // Assert
            assertTrue(result.isEmpty());
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // findHighScoringMatches()
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that {@code findHighScoringMatches()} returns matches whose total
     * goal count is at or above the threshold.
     */
    @Test
    @DisplayName("findHighScoringMatches() returns matches with total goals >= minGoals")
    void findHighScoringMatches_thresholdMet_returnsMatchingMatches() {
        try (MockedStatic<JPAUtil> jpaUtilMock = mockStatic(JPAUtil.class)) {
            // Arrange
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);
            when(entityManager.createQuery(anyString(), eq(MatchEntity.class))).thenReturn(typedQuery);
            when(typedQuery.setParameter(anyString(), any())).thenReturn(typedQuery);
            when(typedQuery.getResultList()).thenReturn(List.of(sampleMatch)); // 5+0 = 5 goals

            // Act
            List<MatchEntity> result = matchRepository.findHighScoringMatches(4);

            // Assert
            assertFalse(result.isEmpty());
            int totalGoals = result.get(0).getHostPoints() + result.get(0).getGuestPoints();
            assertTrue(totalGoals >= 4, "Total goals must be >= 4");
            verify(typedQuery).setParameter("minGoals", 4);
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // updateScore()
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that {@code updateScore()} updates both score fields of an
     * existing match and commits the transaction.
     */
    @Test
    @DisplayName("updateScore() updates host and guest points for an existing match")
    void updateScore_existingMatch_updatesScoreAndReturnsEntity() {
        try (MockedStatic<JPAUtil> jpaUtilMock = mockStatic(JPAUtil.class)) {
            // Arrange
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);
            when(entityManager.find(MatchEntity.class, 1L)).thenReturn(sampleMatch);

            // Act
            Optional<MatchEntity> result = matchRepository.updateScore(1L, 3, 1);

            // Assert
            assertTrue(result.isPresent());
            assertEquals(3, result.get().getHostPoints());
            assertEquals(1, result.get().getGuestPoints());
            verify(transaction).commit();
        }
    }

    /**
     * Verifies that {@code updateScore()} returns an empty Optional and rolls
     * back when the match id is not found.
     *
     * <p>Guards the "update non-existent row" scenario.</p>
     */
    @Test
    @DisplayName("updateScore() returns empty Optional and rolls back when match not found")
    void updateScore_nonExistingMatch_returnsEmptyAndRollsBack() {
        try (MockedStatic<JPAUtil> jpaUtilMock = mockStatic(JPAUtil.class)) {
            // Arrange
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);
            when(entityManager.find(MatchEntity.class, 999L)).thenReturn(null);

            // Act
            Optional<MatchEntity> result = matchRepository.updateScore(999L, 2, 2);

            // Assert
            assertFalse(result.isPresent());
            verify(transaction).rollback();
            verify(transaction, never()).commit();
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // delete()
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that {@code delete()} removes an existing match and returns
     * {@code true}.
     */
    @Test
    @DisplayName("delete() removes an existing match and returns true")
    void delete_existingMatch_removesAndReturnsTrue() {
        try (MockedStatic<JPAUtil> jpaUtilMock = mockStatic(JPAUtil.class)) {
            // Arrange
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);
            when(entityManager.find(MatchEntity.class, 1L)).thenReturn(sampleMatch);
            doNothing().when(entityManager).remove(any());

            // Act
            boolean result = matchRepository.delete(1L);

            // Assert
            assertTrue(result);
            verify(entityManager).remove(sampleMatch);
            verify(transaction).commit();
        }
    }

    /**
     * Verifies that {@code delete()} returns {@code false} and rolls back when
     * the match does not exist in the database.
     */
    @Test
    @DisplayName("delete() returns false and rolls back when match not found")
    void delete_nonExistingMatch_returnsFalseAndRollsBack() {
        try (MockedStatic<JPAUtil> jpaUtilMock = mockStatic(JPAUtil.class)) {
            // Arrange
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);
            when(entityManager.find(MatchEntity.class, 999L)).thenReturn(null);

            // Act
            boolean result = matchRepository.delete(999L);

            // Assert
            assertFalse(result);
            verify(transaction).rollback();
            verify(entityManager, never()).remove(any());
        }
    }
}