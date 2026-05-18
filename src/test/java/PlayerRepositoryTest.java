package org.example.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;
import org.example.entity.PlayerEntity;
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
 * Unit tests for {@link PlayerRepository}.
 *
 * <p>All JPA infrastructure ({@link EntityManager}, {@link EntityTransaction},
 * {@link TypedQuery}) is replaced with Mockito mocks so the tests run
 * completely in-memory without a live database connection.</p>
 *
 * <p>Test structure follows the <b>Arrange – Act – Assert</b> pattern:</p>
 * <ul>
 *   <li><b>Arrange</b> – set up mock behaviour with {@code when(...).thenReturn(...)}</li>
 *   <li><b>Act</b>     – invoke the method under test</li>
 *   <li><b>Assert</b>  – verify the returned value and any side-effects</li>
 * </ul>
 */
@ExtendWith(MockitoExtension.class)
class PlayerRepositoryTest {

    // ── Mocks injected by Mockito ────────────────────────────────────────────

    /** Mock for the JPA {@link EntityManager}; replaces real DB communication. */
    @Mock
    private EntityManager entityManager;

    /** Mock for the active {@link EntityTransaction}. */
    @Mock
    private EntityTransaction transaction;

    /** Mock for a typed JPQL query returning {@link PlayerEntity} results. */
    @Mock
    private TypedQuery<PlayerEntity> typedQuery;

    /** The repository instance under test. */
    private PlayerRepository playerRepository;

    // ── Shared test fixtures ─────────────────────────────────────────────────

    /**
     * A sample {@link PlayerEntity} reused across multiple tests.
     * Pre-populated with stable field values to make assertions predictable.
     */
    private PlayerEntity samplePlayer;

    /**
     * Sets up the repository and a {@link PlayerEntity} fixture before every test.
     * The {@link EntityManager} mock is configured to always return the
     * {@link EntityTransaction} mock so that transaction begin/commit/rollback
     * calls do not throw.
     */
    @BeforeEach
    void setUp() {
        playerRepository = new PlayerRepository();
        samplePlayer = PlayerEntity.builder()
                .name("Robert Lewandowski")
                .age(35)
                .number(9)
                .position("Forward")
                .nationality("Polish")
                .build();
        samplePlayer = spy(samplePlayer);
        doReturn(1L).when(samplePlayer).getId();

        when(entityManager.getTransaction()).thenReturn(transaction);
    }

    // ════════════════════════════════════════════════════════════════════════
    // save()
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that {@code save()} persists the entity and returns it.
     *
     * <p><b>Arrange</b>: mock {@link JPAUtil#getEntityManager()} to return our
     * mock EM; stub {@code persist()} as a no-op.<br>
     * <b>Act</b>: call {@code playerRepository.save(samplePlayer)}.<br>
     * <b>Assert</b>: returned object is the same instance; {@code persist} was
     * called exactly once.</p>
     */
    @Test
    @DisplayName("save() persists a valid player and returns the managed entity")
    void save_validPlayer_persistsAndReturnsEntity() {
        try (MockedStatic<JPAUtil> jpaUtilMock = mockStatic(JPAUtil.class)) {
            // Arrange
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);
            doNothing().when(entityManager).persist(any(PlayerEntity.class));

            // Act
            PlayerEntity result = playerRepository.save(samplePlayer);

            // Assert
            assertNotNull(result, "save() must return a non-null entity");
            assertEquals(samplePlayer, result, "save() must return the same entity that was passed in");
            verify(entityManager, times(1)).persist(samplePlayer);
            verify(transaction, times(1)).begin();
            verify(transaction, times(1)).commit();
        }
    }

    /**
     * Verifies that when {@code persist()} throws a {@link RuntimeException},
     * the transaction is rolled back and the exception propagates to the caller.
     *
     * <p>This guards against silent data corruption when the DB rejects an insert.</p>
     */
    @Test
    @DisplayName("save() rolls back transaction and rethrows when persist() throws")
    void save_persistThrowsException_rollsBackAndRethrows() {
        try (MockedStatic<JPAUtil> jpaUtilMock = mockStatic(JPAUtil.class)) {
            // Arrange
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);
            doThrow(new RuntimeException("DB constraint violation"))
                    .when(entityManager).persist(any(PlayerEntity.class));

            // Act & Assert
            assertThrows(RuntimeException.class,
                    () -> playerRepository.save(samplePlayer),
                    "save() must rethrow the exception from persist()");

            verify(transaction, times(1)).rollback();
            verify(transaction, never()).commit();
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // findById()
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that {@code findById()} returns a non-empty Optional when the
     * entity exists in the database.
     */
    @Test
    @DisplayName("findById() returns a non-empty Optional for an existing player id")
    void findById_existingId_returnsNonEmptyOptional() {
        try (MockedStatic<JPAUtil> jpaUtilMock = mockStatic(JPAUtil.class)) {
            // Arrange
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);
            when(entityManager.find(PlayerEntity.class, 1L)).thenReturn(samplePlayer);

            // Act
            Optional<PlayerEntity> result = playerRepository.findById(1L);

            // Assert
            assertTrue(result.isPresent(), "Optional must be non-empty for an existing id");
            assertEquals("Robert Lewandowski", result.get().getName());
        }
    }

    /**
     * Verifies that {@code findById()} returns an empty Optional when the
     * entity is not found (the EM returns {@code null}).
     */
    @Test
    @DisplayName("findById() returns empty Optional when player does not exist")
    void findById_nonExistingId_returnsEmptyOptional() {
        try (MockedStatic<JPAUtil> jpaUtilMock = mockStatic(JPAUtil.class)) {
            // Arrange
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);
            when(entityManager.find(PlayerEntity.class, 999L)).thenReturn(null);

            // Act
            Optional<PlayerEntity> result = playerRepository.findById(999L);

            // Assert
            assertFalse(result.isPresent(), "Optional must be empty when EM returns null");
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // findAll()
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that {@code findAll()} returns all players returned by the JPQL query.
     */
    @Test
    @DisplayName("findAll() returns a list of all players from the query result")
    void findAll_returnsAllPlayersFromQuery() {
        try (MockedStatic<JPAUtil> jpaUtilMock = mockStatic(JPAUtil.class)) {
            // Arrange
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);
            List<PlayerEntity> expectedList = List.of(samplePlayer);
            when(entityManager.createQuery(anyString(), eq(PlayerEntity.class))).thenReturn(typedQuery);
            when(typedQuery.getResultList()).thenReturn(expectedList);

            // Act
            List<PlayerEntity> result = playerRepository.findAll();

            // Assert
            assertEquals(1, result.size(), "findAll() must return exactly one player");
            assertEquals("Robert Lewandowski", result.get(0).getName());
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // findByPosition()
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that {@code findByPosition()} filters players by position correctly.
     */
    @Test
    @DisplayName("findByPosition() returns players matching the given position")
    void findByPosition_forwardPosition_returnsMatchingPlayers() {
        try (MockedStatic<JPAUtil> jpaUtilMock = mockStatic(JPAUtil.class)) {
            // Arrange
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);
            when(entityManager.createQuery(anyString(), eq(PlayerEntity.class))).thenReturn(typedQuery);
            when(typedQuery.setParameter(anyString(), any())).thenReturn(typedQuery);
            when(typedQuery.getResultList()).thenReturn(List.of(samplePlayer));

            // Act
            List<PlayerEntity> result = playerRepository.findByPosition("Forward");

            // Assert
            assertFalse(result.isEmpty(), "Result list must not be empty for position 'Forward'");
            assertEquals("Forward", result.get(0).getPosition());
            verify(typedQuery).setParameter("pos", "Forward");
        }
    }

    /**
     * Verifies that {@code findByPosition()} returns an empty list when no
     * players match the given position.
     */
    @Test
    @DisplayName("findByPosition() returns empty list when no player matches")
    void findByPosition_noMatch_returnsEmptyList() {
        try (MockedStatic<JPAUtil> jpaUtilMock = mockStatic(JPAUtil.class)) {
            // Arrange
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);
            when(entityManager.createQuery(anyString(), eq(PlayerEntity.class))).thenReturn(typedQuery);
            when(typedQuery.setParameter(anyString(), any())).thenReturn(typedQuery);
            when(typedQuery.getResultList()).thenReturn(List.of());

            // Act
            List<PlayerEntity> result = playerRepository.findByPosition("Goalkeeper");

            // Assert
            assertTrue(result.isEmpty(), "Result list must be empty when no player matches");
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // findByAgeRange()
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that {@code findByAgeRange()} returns players within the specified
     * inclusive age bounds.
     */
    @Test
    @DisplayName("findByAgeRange() returns players whose age falls within [min, max]")
    void findByAgeRange_validRange_returnsPlayersInRange() {
        try (MockedStatic<JPAUtil> jpaUtilMock = mockStatic(JPAUtil.class)) {
            // Arrange
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);
            when(entityManager.createQuery(anyString(), eq(PlayerEntity.class))).thenReturn(typedQuery);
            when(typedQuery.setParameter(anyString(), any())).thenReturn(typedQuery);
            when(typedQuery.getResultList()).thenReturn(List.of(samplePlayer));

            // Act
            List<PlayerEntity> result = playerRepository.findByAgeRange(30, 40);

            // Assert
            assertEquals(1, result.size());
            assertTrue(result.get(0).getAge() >= 30 && result.get(0).getAge() <= 40,
                    "Player age must be within the requested range");
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // updateNumber()
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that {@code updateNumber()} updates the jersey number of an
     * existing player and returns the updated entity.
     */
    @Test
    @DisplayName("updateNumber() updates jersey number for an existing player and returns updated entity")
    void updateNumber_existingPlayer_updatesNumberAndReturnsEntity() {
        try (MockedStatic<JPAUtil> jpaUtilMock = mockStatic(JPAUtil.class)) {
            // Arrange
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);
            when(entityManager.find(PlayerEntity.class, 1L)).thenReturn(samplePlayer);

            // Act
            Optional<PlayerEntity> result = playerRepository.updateNumber(1L, 99);

            // Assert
            assertTrue(result.isPresent(), "updateNumber() must return a non-empty Optional on success");
            assertEquals(99, result.get().getNumber(), "Jersey number must be updated to 99");
            verify(transaction).commit();
        }
    }

    /**
     * Verifies that {@code updateNumber()} returns an empty Optional and rolls
     * back the transaction when the player does not exist.
     *
     * <p>This tests the "not found" guard in the update method.</p>
     */
    @Test
    @DisplayName("updateNumber() returns empty Optional and rolls back when player not found")
    void updateNumber_nonExistingPlayer_returnsEmptyOptionalAndRollsBack() {
        try (MockedStatic<JPAUtil> jpaUtilMock = mockStatic(JPAUtil.class)) {
            // Arrange
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);
            when(entityManager.find(PlayerEntity.class, 999L)).thenReturn(null);

            // Act
            Optional<PlayerEntity> result = playerRepository.updateNumber(999L, 99);

            // Assert
            assertFalse(result.isPresent(), "updateNumber() must return empty Optional when player not found");
            verify(transaction).rollback();
            verify(transaction, never()).commit();
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // delete()
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that {@code delete()} removes an existing player entity and
     * returns {@code true}.
     */
    @Test
    @DisplayName("delete() removes an existing player and returns true")
    void delete_existingPlayer_removesEntityAndReturnsTrue() {
        try (MockedStatic<JPAUtil> jpaUtilMock = mockStatic(JPAUtil.class)) {
            // Arrange
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);
            when(entityManager.find(PlayerEntity.class, 1L)).thenReturn(samplePlayer);
            doNothing().when(entityManager).remove(any());

            // Act
            boolean result = playerRepository.delete(1L);

            // Assert
            assertTrue(result, "delete() must return true for an existing player");
            verify(entityManager).remove(samplePlayer);
            verify(transaction).commit();
        }
    }

    /**
     * Verifies that {@code delete()} returns {@code false} and rolls back the
     * transaction when the player is not found.
     */
    @Test
    @DisplayName("delete() returns false and rolls back when player does not exist")
    void delete_nonExistingPlayer_returnsFalseAndRollsBack() {
        try (MockedStatic<JPAUtil> jpaUtilMock = mockStatic(JPAUtil.class)) {
            // Arrange
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);
            when(entityManager.find(PlayerEntity.class, 999L)).thenReturn(null);

            // Act
            boolean result = playerRepository.delete(999L);

            // Assert
            assertFalse(result, "delete() must return false when player not found");
            verify(transaction).rollback();
            verify(entityManager, never()).remove(any());
        }
    }
}