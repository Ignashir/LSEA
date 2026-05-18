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
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class TeamRepositoryTest {

    @Mock
    private EntityManager entityManager;

    @Mock
    private EntityTransaction transaction;

    @Mock
    private TypedQuery<TeamEntity> typedQuery;

    private TeamRepository teamRepository;

    private TeamEntity sampleTeam;
    private CoachEntity sampleCoach;
    private PlayerEntity samplePlayer;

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
        sampleCoach = Mockito.spy(sampleCoach);
        Mockito.doReturn(10L).when(sampleCoach).getId();

        sampleTeam = TeamEntity.builder()
                .name("FC Barcelona")
                .country("Spain")
                .foundedYear(1899)
                .coach(sampleCoach)
                .players(new ArrayList<>())
                .build();
        sampleTeam = Mockito.spy(sampleTeam);
        Mockito.doReturn(1L).when(sampleTeam).getId();

        samplePlayer = PlayerEntity.builder()
                .name("Robert Lewandowski")
                .age(35)
                .number(9)
                .position("Forward")
                .nationality("Polish")
                .teams(new ArrayList<>())
                .build();
        samplePlayer = Mockito.spy(samplePlayer);
        Mockito.doReturn(5L).when(samplePlayer).getId();

        Mockito.when(entityManager.getTransaction()).thenReturn(transaction);
    }

    @Test
    @DisplayName("save() persists a valid team and returns the managed entity")
    void save_validTeam_persistsAndReturnsEntity() {
        try (MockedStatic<JPAUtil> jpaUtilMock = Mockito.mockStatic(JPAUtil.class)) {
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);

            TeamEntity result = teamRepository.save(sampleTeam);

            assertNotNull(result);
            assertEquals("FC Barcelona", result.getName());
            
            Mockito.verify(entityManager, Mockito.times(1)).persist(sampleTeam);
            Mockito.verify(transaction, Mockito.times(1)).begin();
            Mockito.verify(transaction, Mockito.times(1)).commit();
        }
    }

    @Test
    @DisplayName("save() rolls back and rethrows when persist() throws")
    void save_persistThrows_rollsBackAndRethrows() {
        try (MockedStatic<JPAUtil> jpaUtilMock = Mockito.mockStatic(JPAUtil.class)) {
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);
            Mockito.doThrow(new RuntimeException("unique name violation"))
                    .when(entityManager).persist(Mockito.any(TeamEntity.class));

            assertThrows(RuntimeException.class, () -> teamRepository.save(sampleTeam));
            
            Mockito.verify(transaction, Mockito.times(1)).rollback();
            Mockito.verify(transaction, Mockito.never()).commit();
        }
    }

    @Test
    @DisplayName("findById() returns non-empty Optional for an existing team id")
    void findById_existingId_returnsNonEmptyOptional() {
        try (MockedStatic<JPAUtil> jpaUtilMock = Mockito.mockStatic(JPAUtil.class)) {
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);
            Mockito.when(entityManager.find(TeamEntity.class, 1L)).thenReturn(sampleTeam);

            Optional<TeamEntity> result = teamRepository.findById(1L);

            assertTrue(result.isPresent());
            assertEquals("FC Barcelona", result.get().getName());
        }
    }

    @Test
    @DisplayName("findById() returns empty Optional when team does not exist")
    void findById_nonExistingId_returnsEmptyOptional() {
        try (MockedStatic<JPAUtil> jpaUtilMock = Mockito.mockStatic(JPAUtil.class)) {
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);
            // No stubbing needed: Mockito naturally returns null for unconfigured find() calls

            Optional<TeamEntity> result = teamRepository.findById(999L);

            assertFalse(result.isPresent());
        }
    }

    @Test
    @DisplayName("findAll() returns all teams from JPQL query result")
    void findAll_returnsAllTeamsFromQuery() {
        try (MockedStatic<JPAUtil> jpaUtilMock = Mockito.mockStatic(JPAUtil.class)) {
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);
            Mockito.when(entityManager.createQuery(Mockito.anyString(), Mockito.eq(TeamEntity.class))).thenReturn(typedQuery);
            Mockito.when(typedQuery.getResultList()).thenReturn(List.of(sampleTeam));

            List<TeamEntity> result = teamRepository.findAll();

            assertEquals(1, result.size());
            assertEquals("FC Barcelona", result.get(0).getName());
        }
    }

    @Test
    @DisplayName("updateCoachFormation() updates formation and returns updated team for existing team")
    void updateCoachFormation_existingTeam_updatesFormationAndReturnsEntity() {
        try (MockedStatic<JPAUtil> jpaUtilMock = Mockito.mockStatic(JPAUtil.class)) {
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);
            Mockito.when(entityManager.find(TeamEntity.class, 1L)).thenReturn(sampleTeam);

            Optional<TeamEntity> result = teamRepository.updateCoachFormation(1L, "3-4-3");

            assertTrue(result.isPresent());
            assertEquals("3-4-3", result.get().getCoach().getPreferredFormation());
            Mockito.verify(transaction, Mockito.times(1)).commit();
        }
    }

    @Test
    @DisplayName("updateCoachFormation() returns empty Optional and rolls back when team not found")
    void updateCoachFormation_nonExistingTeam_returnsEmptyAndRollsBack() {
        try (MockedStatic<JPAUtil> jpaUtilMock = Mockito.mockStatic(JPAUtil.class)) {
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);
            // No stubbing needed: find() naturally returns null, triggering the target rollback path

            Optional<TeamEntity> result = teamRepository.updateCoachFormation(999L, "4-4-2");

            assertFalse(result.isPresent());
            Mockito.verify(transaction, Mockito.times(1)).rollback();
            Mockito.verify(transaction, Mockito.never()).commit();
        }
    }

    @Test
    @DisplayName("addPlayerToTeam() links player to team and returns updated team")
    void addPlayerToTeam_existingTeamAndPlayer_linksAndReturnsTeam() {
        try (MockedStatic<JPAUtil> jpaUtilMock = Mockito.mockStatic(JPAUtil.class)) {
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);
            Mockito.when(entityManager.find(TeamEntity.class, 1L)).thenReturn(sampleTeam);
            Mockito.when(entityManager.find(PlayerEntity.class, 5L)).thenReturn(samplePlayer);

            Optional<TeamEntity> result = teamRepository.addPlayerToTeam(1L, 5L);

            assertTrue(result.isPresent());
            assertTrue(result.get().getPlayers().contains(samplePlayer),
                    "Player must be in the team's player list after addPlayerToTeam()");
            Mockito.verify(transaction, Mockito.times(1)).commit();
        }
    }

    @Test
    @DisplayName("addPlayerToTeam() returns empty Optional and rolls back when team not found")
    void addPlayerToTeam_teamNotFound_returnsEmptyAndRollsBack() {
        try (MockedStatic<JPAUtil> jpaUtilMock = Mockito.mockStatic(JPAUtil.class)) {
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);
            Mockito.when(entityManager.find(PlayerEntity.class, 5L)).thenReturn(samplePlayer);

            Optional<TeamEntity> result = teamRepository.addPlayerToTeam(999L, 5L);

            assertFalse(result.isPresent());
            Mockito.verify(transaction, Mockito.times(1)).rollback();
            Mockito.verify(transaction, Mockito.never()).commit();
        }
    }

    @Test
    @DisplayName("addPlayerToTeam() returns empty Optional and rolls back when player not found")
    void addPlayerToTeam_playerNotFound_returnsEmptyAndRollsBack() {
        try (MockedStatic<JPAUtil> jpaUtilMock = Mockito.mockStatic(JPAUtil.class)) {
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);
            Mockito.when(entityManager.find(TeamEntity.class, 1L)).thenReturn(sampleTeam);

            Optional<TeamEntity> result = teamRepository.addPlayerToTeam(1L, 999L);

            assertFalse(result.isPresent());
            Mockito.verify(transaction, Mockito.times(1)).rollback();
            Mockito.verify(transaction, Mockito.never()).commit();
        }
    }

    @Test
    @DisplayName("delete() removes an existing team and returns true")
    void delete_existingTeam_removesAndReturnsTrue() {
        try (MockedStatic<JPAUtil> jpaUtilMock = Mockito.mockStatic(JPAUtil.class)) {
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);
            Mockito.when(entityManager.find(TeamEntity.class, 1L)).thenReturn(sampleTeam);

            boolean result = teamRepository.delete(1L);

            assertTrue(result);
            Mockito.verify(entityManager, Mockito.times(1)).remove(sampleTeam);
            Mockito.verify(transaction, Mockito.times(1)).commit();
        }
    }

    @Test
    @DisplayName("delete() returns false and rolls back when team not found")
    void delete_nonExistingTeam_returnsFalseAndRollsBack() {
        try (MockedStatic<JPAUtil> jpaUtilMock = Mockito.mockStatic(JPAUtil.class)) {
            jpaUtilMock.when(JPAUtil::getEntityManager).thenReturn(entityManager);

            boolean result = teamRepository.delete(999L);

            assertFalse(result);
            Mockito.verify(transaction, Mockito.times(1)).rollback();
            Mockito.verify(entityManager, Mockito.never()).remove(Mockito.any());
        }
    }
}