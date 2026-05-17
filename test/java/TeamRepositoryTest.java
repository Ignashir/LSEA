package org.example.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;
import org.example.entity.CoachEntity;
import org.example.entity.PlayerEntity;
import org.example.entity.TeamEntity;
import org.example.util.JPAUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link TeamRepository}.
 *
 * <p>Tests cover CRUD operations, the Many-to-Many player association,
 * and the coach formation update.  All JPA infrastructure is mocked so
 * no database connection is required.</p>
 */
@ExtendWith(MockitoExtension.class)
class TeamRepositoryTest {

    // ── Mocks ────────────────────────────────────────────────────────────────

    /** Mock {@link EntityManager} — replaces real DB communication. */
    @Mock
    private EntityManager entityManager;

    /** Mock {@link EntityTransaction} — lets us verify transactional behaviour. */
    @Mock
    private EntityTransaction transaction;

    /** Mock typed query returning {@link TeamEntity} objects. */
    @Mock
    private TypedQuery<TeamEntity> typedQuery;

    /** The repository under test. */
    private TeamRepository teamRepository;

    // ── Fixtures ─────────────────────────────────────────────────────────────

    /** Reusable {@link TeamEntity} with a spy so {@code getId()} can be stubbed. */
    private TeamEntity sampleTeam;

    /** Reusable {@link CoachEntity} with a spy for id stubbing. */
    private CoachEntity sampleCoach;

    /** Reusable {@link PlayerEntity} with a spy for id stubbing. */
    private PlayerEntity samplePlayer;

    /**
     * Creates fresh fixture entities and wires the EM mock before each test.
     */
    @BeforeEach
    void setUp() {
        teamRepository = new TeamRepository();

        sampleCoach = CoachEntity.builder()
                .name("Pep Guardiola")
                .age(53)
                .yearsOfExperience(15)
                .preferredFormation("4-3-3")
                .nationality("Spanish")
                .build();
        sampleCoach = spy(sampleCoach);
        doReturn(10L).when(sampleCoach).getId();

        sampleTeam = TeamEntity.builder()
                .name("FC Barcelona")
                .country("Spain")
                .foundedYear(1899)
                .coach(sampleCoach)
                .players(new ArrayList<>())
                .build();
        sampleTeam = spy(sampleTeam);
        doReturn(1L).when(sampleTeam).getId();

        samplePlayer = PlayerEntity.builder()
                .name("Robert Lewandowski")
                .age(35)
                .number(9)
                .position("Forward")
                .nationality("Polish")
                .teams(new ArrayList<>())
                .build();
        samplePlayer = spy(samplePlayer);
        doReturn(5L).when(samplePlayer).getId();

        when(entityManager.getTransaction()).thenReturn(transaction);
    }

    // ════════════════════════════════════════════════════════════════════════
    // save()
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that {@code save()} persists the team entity and returns it.
     */
    @Test
    @DisplayName("save() persists a valid team and returns the managed entity")
    void save_validTeam_persistsAndReturnsEntity() {
        try (MockedStatic<JPAUtil> jpaUtilMock = mockStatic(JPAUtil.class)) {
            // Arrange
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);
            doNothing().when(entityManager).persist(any(TeamEntity.class));

            // Act
            TeamEntity result = teamRepository.save(sampleTeam);

            // Assert
            assertNotNull(result);
            assertEquals("FC Barcelona", result.getName());
            verify(entityManager).persist(sampleTeam);
            verify(transaction).begin();
            verify(transaction).commit();
        }
    }

    /**
     * Verifies that {@code save()} rolls back and rethrows when the underlying
     * persist operation fails.
     */
    @Test
    @DisplayName("save() rolls back and rethrows when persist() throws")
    void save_persistThrows_rollsBackAndRethrows() {
        try (MockedStatic<JPAUtil> jpaUtilMock = mockStatic(JPAUtil.class)) {
            // Arrange
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);
            doThrow(new RuntimeException("unique name violation"))
                    .when(entityManager).persist(any(TeamEntity.class));

            // Act & Assert
            assertThrows(RuntimeException.class, () -> teamRepository.save(sampleTeam));
            verify(transaction).rollback();
            verify(transaction, never()).commit();
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // findById()
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that {@code findById()} returns a populated Optional for an
     * existing team id.
     */
    @Test
    @DisplayName("findById() returns non-empty Optional for an existing team id")
    void findById_existingId_returnsNonEmptyOptional() {
        try (MockedStatic<JPAUtil> jpaUtilMock = mockStatic(JPAUtil.class)) {
            // Arrange
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);
            when(entityManager.find(TeamEntity.class, 1L)).thenReturn(sampleTeam);

            // Act
            Optional<TeamEntity> result = teamRepository.findById(1L);

            // Assert
            assertTrue(result.isPresent());
            assertEquals("FC Barcelona", result.get().getName());
        }
    }

    /**
     * Verifies that {@code findById()} returns an empty Optional when the team
     * is not found.
     */
    @Test
    @DisplayName("findById() returns empty Optional when team does not exist")
    void findById_nonExistingId_returnsEmptyOptional() {
        try (MockedStatic<JPAUtil> jpaUtilMock = mockStatic(JPAUtil.class)) {
            // Arrange
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);
            when(entityManager.find(TeamEntity.class, 999L)).thenReturn(null);

            // Act
            Optional<TeamEntity> result = teamRepository.findById(999L);

            // Assert
            assertFalse(result.isPresent());
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // findAll()
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that {@code findAll()} returns all teams from the JPQL result.
     */
    @Test
    @DisplayName("findAll() returns all teams from JPQL query result")
    void findAll_returnsAllTeamsFromQuery() {
        try (MockedStatic<JPAUtil> jpaUtilMock = mockStatic(JPAUtil.class)) {
            // Arrange
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);
            when(entityManager.createQuery(anyString(), eq(TeamEntity.class))).thenReturn(typedQuery);
            when(typedQuery.getResultList()).thenReturn(List.of(sampleTeam));

            // Act
            List<TeamEntity> result = teamRepository.findAll();

            // Assert
            assertEquals(1, result.size());
            assertEquals("FC Barcelona", result.get(0).getName());
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // updateCoachFormation()
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that {@code updateCoachFormation()} changes the coach's formation
     * string and commits the transaction for an existing team.
     */
    @Test
    @DisplayName("updateCoachFormation() updates formation and returns updated team for existing team")
    void updateCoachFormation_existingTeam_updatesFormationAndReturnsEntity() {
        try (MockedStatic<JPAUtil> jpaUtilMock = mockStatic(JPAUtil.class)) {
            // Arrange
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);
            when(entityManager.find(TeamEntity.class, 1L)).thenReturn(sampleTeam);

            // Act
            Optional<TeamEntity> result = teamRepository.updateCoachFormation(1L, "3-4-3");

            // Assert
            assertTrue(result.isPresent());
            assertEquals("3-4-3", result.get().getCoach().getPreferredFormation());
            verify(transaction).commit();
        }
    }

    /**
     * Verifies that {@code updateCoachFormation()} returns empty Optional and
     * rolls back when no team is found for the given id.
     */
    @Test
    @DisplayName("updateCoachFormation() returns empty Optional and rolls back when team not found")
    void updateCoachFormation_nonExistingTeam_returnsEmptyAndRollsBack() {
        try (MockedStatic<JPAUtil> jpaUtilMock = mockStatic(JPAUtil.class)) {
            // Arrange
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);
            when(entityManager.find(TeamEntity.class, 999L)).thenReturn(null);

            // Act
            Optional<TeamEntity> result = teamRepository.updateCoachFormation(999L, "4-4-2");

            // Assert
            assertFalse(result.isPresent());
            verify(transaction).rollback();
            verify(transaction, never()).commit();
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // addPlayerToTeam()
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Verifies that {@code addPlayerToTeam()} successfully links a player to a
     * team and returns the updated team entity.
     */
    @Test
    @DisplayName("addPlayerToTeam() links player to team and returns updated team")
    void addPlayerToTeam_existingTeamAndPlayer_linksAndReturnsTeam() {
        try (MockedStatic<JPAUtil> jpaUtilMock = mockStatic(JPAUtil.class)) {
            // Arrange
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);
            when(entityManager.find(TeamEntity.class, 1L)).thenReturn(sampleTeam);
            when(entityManager.find(PlayerEntity.class, 5L)).thenReturn(samplePlayer);

            // Act
            Optional<TeamEntity> result = teamRepository.addPlayerToTeam(1L, 5L);

            // Assert
            assertTrue(result.isPresent());
            assertTrue(result.get().getPlayers().contains(samplePlayer),
                    "Player must be in the team's player list after addPlayerToTeam()");
            verify(transaction).commit();
        }
    }

    /**
     * Verifies that {@code addPlayerToTeam()} returns empty Optional and rolls
     * back when the team is not found.
     */
    @Test
    @DisplayName("addPlayerToTeam() returns empty Optional and rolls back when team not found")
    void addPlayerToTeam_teamNotFound_returnsEmptyAndRollsBack() {
        try (MockedStatic<JPAUtil> jpaUtilMock = mockStatic(JPAUtil.class)) {
            // Arrange
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);
            when(entityManager.find(TeamEntity.class, 999L)).thenReturn(null);
            when(entityManager.find(PlayerEntity.class, 5L)).thenReturn(samplePlayer);

            // Act
            Optional<TeamEntity> result = teamRepository.addPlayerToTeam(999L, 5L);

            // Assert
            assertFalse(result.isPresent());
            verify(transaction).rollback();
            verify(transaction, never()).commit();
        }
    }

    /**
     * Verifies that {@code addPlayerToTeam()} returns empty Optional and rolls
     * back when the player is not found.
     */
    @Test
    @DisplayName("addPlayerToTeam() returns empty Optional and rolls back when player not found")
    void addPlayerToTeam_playerNotFound_returnsEmptyAndRollsBack() {
        try (MockedStatic<JPAUtil> jpaUtilMock = mockStatic(JPAUtil.class)) {
            // Arrange
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);
            when(entityManager.find(TeamEntity.class, 1L)).thenReturn(sampleTeam);
            when(entityManager.find(PlayerEntity.class, 999L)).thenReturn(null);

            // Act
            Optional<TeamEntity> result = teamRepository.addPlayerToTeam(1L, 999L);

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
     * Verifies that {@code delete()} removes an existing team and returns
     * {@code true}.
     */
    @Test
    @DisplayName("delete() removes an existing team and returns true")
    void delete_existingTeam_removesAndReturnsTrue() {
        try (MockedStatic<JPAUtil> jpaUtilMock = mockStatic(JPAUtil.class)) {
            // Arrange
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);
            when(entityManager.find(TeamEntity.class, 1L)).thenReturn(sampleTeam);
            doNothing().when(entityManager).remove(any());

            // Act
            boolean result = teamRepository.delete(1L);

            // Assert
            assertTrue(result);
            verify(entityManager).remove(sampleTeam);
            verify(transaction).commit();
        }
    }

    /**
     * Verifies that {@code delete()} returns {@code false} and rolls back when
     * the team is not found.
     */
    @Test
    @DisplayName("delete() returns false and rolls back when team not found")
    void delete_nonExistingTeam_returnsFalseAndRollsBack() {
        try (MockedStatic<JPAUtil> jpaUtilMock = mockStatic(JPAUtil.class)) {
            // Arrange
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);
            when(entityManager.find(TeamEntity.class, 999L)).thenReturn(null);

            // Act
            boolean result = teamRepository.delete(999L);

            // Assert
            assertFalse(result);
            verify(transaction).rollback();
            verify(entityManager, never()).remove(any());
        }
    }
}