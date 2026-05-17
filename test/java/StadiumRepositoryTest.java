package org.example.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;
import org.example.entity.AddressEntity;
import org.example.entity.StadiumEntity;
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
 * Unit tests for {@link StadiumRepository}.
 *
 * <p>All JPA infrastructure is replaced by Mockito mocks.
 * Tests follow the <b>Arrange – Act – Assert</b> pattern and each test
 * verifies exactly one behaviour of the repository method.</p>
 */
@ExtendWith(MockitoExtension.class)
class StadiumRepositoryTest {

    // ── Mocks ────────────────────────────────────────────────────────────────

    /** Mock {@link EntityManager} — replaces real DB calls. */
    @Mock
    private EntityManager entityManager;

    /** Mock {@link EntityTransaction} — allows verifying begin/commit/rollback. */
    @Mock
    private EntityTransaction transaction;

    /** Mock {@link TypedQuery} for queries returning {@link StadiumEntity}. */
    @Mock
    private TypedQuery<StadiumEntity> typedQuery;

    /** Repository instance under test. */
    private StadiumRepository stadiumRepository;

    // ── Fixtures ─────────────────────────────────────────────────────────────

    /**
     * A reusable {@link StadiumEntity} fixture with known field values.
     * Wrapped in a spy so we can stub {@code getId()} without a real DB sequence.
     */
    private StadiumEntity sampleStadium;

    /**
     * Initialises the repository and the stadium fixture before each test.
     * The EM mock is pre-configured to return the transaction mock.
     */
    @BeforeEach
    void setUp() {
        stadiumRepository = new StadiumRepository();

        AddressEntity address = AddressEntity.builder()
                .city("Barcelona")
                .street("Carrer d'Aristides Maillol")
                .build();

        sampleStadium = StadiumEntity.builder()
                .name("Camp Nou")
                .homeTeam("FC Barcelona")
                .capacity(99_354)
                .address(address)
                .build();

        sampleStadium = spy(sampleStadium);
        doReturn(1L).when(sampleStadium).getId();

        when(entityManager.getTransaction()).thenReturn(transaction);
    }

    // ════════════════════════════════════════════════════════════════════════
    // save()
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that {@code save()} persists the stadium entity and returns it.
     */
    @Test
    @DisplayName("save() persists a valid stadium and returns the managed entity")
    void save_validStadium_persistsAndReturnsEntity() {
        try (MockedStatic<JPAUtil> jpaUtilMock = mockStatic(JPAUtil.class)) {
            // Arrange
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);
            doNothing().when(entityManager).persist(any(StadiumEntity.class));

            // Act
            StadiumEntity result = stadiumRepository.save(sampleStadium);

            // Assert
            assertNotNull(result);
            assertEquals("Camp Nou", result.getName());
            verify(entityManager).persist(sampleStadium);
            verify(transaction).begin();
            verify(transaction).commit();
        }
    }

    /**
     * Verifies that {@code save()} rolls back the transaction and re-throws the
     * exception when the underlying {@code persist()} call fails.
     */
    @Test
    @DisplayName("save() rolls back and rethrows when persist() throws RuntimeException")
    void save_persistThrows_rollsBackAndRethrows() {
        try (MockedStatic<JPAUtil> jpaUtilMock = mockStatic(JPAUtil.class)) {
            // Arrange
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);
            doThrow(new RuntimeException("unique constraint violation"))
                    .when(entityManager).persist(any(StadiumEntity.class));

            // Act & Assert
            assertThrows(RuntimeException.class, () -> stadiumRepository.save(sampleStadium));
            verify(transaction).rollback();
            verify(transaction, never()).commit();
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // findById()
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that {@code findById()} wraps the found entity in a non-empty
     * Optional.
     */
    @Test
    @DisplayName("findById() returns non-empty Optional when stadium exists")
    void findById_existingId_returnsNonEmptyOptional() {
        try (MockedStatic<JPAUtil> jpaUtilMock = mockStatic(JPAUtil.class)) {
            // Arrange
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);
            when(entityManager.find(StadiumEntity.class, 1L)).thenReturn(sampleStadium);

            // Act
            Optional<StadiumEntity> result = stadiumRepository.findById(1L);

            // Assert
            assertTrue(result.isPresent());
            assertEquals("Camp Nou", result.get().getName());
        }
    }

    /**
     * Verifies that {@code findById()} returns an empty Optional when no
     * stadium exists with the given id.
     */
    @Test
    @DisplayName("findById() returns empty Optional when stadium does not exist")
    void findById_nonExistingId_returnsEmptyOptional() {
        try (MockedStatic<JPAUtil> jpaUtilMock = mockStatic(JPAUtil.class)) {
            // Arrange
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);
            when(entityManager.find(StadiumEntity.class, 999L)).thenReturn(null);

            // Act
            Optional<StadiumEntity> result = stadiumRepository.findById(999L);

            // Assert
            assertFalse(result.isPresent());
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // findAll()
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that {@code findAll()} delegates to the JPQL query and returns
     * the full list of stadiums.
     */
    @Test
    @DisplayName("findAll() returns all stadiums from JPQL query result")
    void findAll_returnsAllStadiumsFromQuery() {
        try (MockedStatic<JPAUtil> jpaUtilMock = mockStatic(JPAUtil.class)) {
            // Arrange
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);
            when(entityManager.createQuery(anyString(), eq(StadiumEntity.class))).thenReturn(typedQuery);
            when(typedQuery.getResultList()).thenReturn(List.of(sampleStadium));

            // Act
            List<StadiumEntity> result = stadiumRepository.findAll();

            // Assert
            assertEquals(1, result.size());
            assertEquals("Camp Nou", result.get(0).getName());
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // findByMinCapacity()
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that {@code findByMinCapacity()} passes the correct parameter to
     * the query and returns matching stadiums.
     */
    @Test
    @DisplayName("findByMinCapacity() returns stadiums whose capacity is >= minCapacity")
    void findByMinCapacity_validThreshold_returnsMatchingStadiums() {
        try (MockedStatic<JPAUtil> jpaUtilMock = mockStatic(JPAUtil.class)) {
            // Arrange
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);
            when(entityManager.createQuery(anyString(), eq(StadiumEntity.class))).thenReturn(typedQuery);
            when(typedQuery.setParameter(anyString(), any())).thenReturn(typedQuery);
            when(typedQuery.getResultList()).thenReturn(List.of(sampleStadium));

            // Act
            List<StadiumEntity> result = stadiumRepository.findByMinCapacity(80_000);

            // Assert
            assertFalse(result.isEmpty());
            assertTrue(result.get(0).getCapacity() >= 80_000,
                    "Returned stadium capacity must be >= 80 000");
            verify(typedQuery).setParameter("minCap", 80_000);
        }
    }

    /**
     * Verifies that {@code findByMinCapacity()} returns an empty list when no
     * stadium meets the capacity threshold.
     */
    @Test
    @DisplayName("findByMinCapacity() returns empty list when no stadium meets threshold")
    void findByMinCapacity_noMatch_returnsEmptyList() {
        try (MockedStatic<JPAUtil> jpaUtilMock = mockStatic(JPAUtil.class)) {
            // Arrange
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);
            when(entityManager.createQuery(anyString(), eq(StadiumEntity.class))).thenReturn(typedQuery);
            when(typedQuery.setParameter(anyString(), any())).thenReturn(typedQuery);
            when(typedQuery.getResultList()).thenReturn(List.of());

            // Act
            List<StadiumEntity> result = stadiumRepository.findByMinCapacity(200_000);

            // Assert
            assertTrue(result.isEmpty());
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // updateCapacity()
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that {@code updateCapacity()} updates the capacity field of an
     * existing stadium and returns the updated entity.
     */
    @Test
    @DisplayName("updateCapacity() updates capacity and returns updated entity for existing stadium")
    void updateCapacity_existingStadium_updatesCapacityAndReturnsEntity() {
        try (MockedStatic<JPAUtil> jpaUtilMock = mockStatic(JPAUtil.class)) {
            // Arrange
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);
            when(entityManager.find(StadiumEntity.class, 1L)).thenReturn(sampleStadium);

            // Act
            Optional<StadiumEntity> result = stadiumRepository.updateCapacity(1L, 105_000);

            // Assert
            assertTrue(result.isPresent());
            assertEquals(105_000, result.get().getCapacity());
            verify(transaction).commit();
        }
    }

    /**
     * Verifies that {@code updateCapacity()} returns an empty Optional and rolls
     * back when the stadium id does not exist.
     *
     * <p>This is the "not-found guard" for the update operation.</p>
     */
    @Test
    @DisplayName("updateCapacity() returns empty Optional and rolls back when stadium not found")
    void updateCapacity_nonExistingStadium_returnsEmptyAndRollsBack() {
        try (MockedStatic<JPAUtil> jpaUtilMock = mockStatic(JPAUtil.class)) {
            // Arrange
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);
            when(entityManager.find(StadiumEntity.class, 999L)).thenReturn(null);

            // Act
            Optional<StadiumEntity> result = stadiumRepository.updateCapacity(999L, 50_000);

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
     * Verifies that {@code delete()} removes an existing stadium and returns
     * {@code true}.
     */
    @Test
    @DisplayName("delete() removes existing stadium and returns true")
    void delete_existingStadium_removesEntityAndReturnsTrue() {
        try (MockedStatic<JPAUtil> jpaUtilMock = mockStatic(JPAUtil.class)) {
            // Arrange
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);
            when(entityManager.find(StadiumEntity.class, 1L)).thenReturn(sampleStadium);
            doNothing().when(entityManager).remove(any());

            // Act
            boolean result = stadiumRepository.delete(1L);

            // Assert
            assertTrue(result);
            verify(entityManager).remove(sampleStadium);
            verify(transaction).commit();
        }
    }

    /**
     * Verifies that {@code delete()} returns {@code false} and rolls back when
     * the stadium does not exist.
     */
    @Test
    @DisplayName("delete() returns false and rolls back when stadium not found")
    void delete_nonExistingStadium_returnsFalseAndRollsBack() {
        try (MockedStatic<JPAUtil> jpaUtilMock = mockStatic(JPAUtil.class)) {
            // Arrange
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);
            when(entityManager.find(StadiumEntity.class, 999L)).thenReturn(null);

            // Act
            boolean result = stadiumRepository.delete(999L);

            // Assert
            assertFalse(result);
            verify(transaction).rollback();
            verify(entityManager, never()).remove(any());
        }
    }
}