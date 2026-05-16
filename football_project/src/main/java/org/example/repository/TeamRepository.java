package org.example.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.example.entity.TeamEntity;
import org.example.entity.PlayerEntity;
import org.example.util.JPAUtil;

import java.util.List;
import java.util.Optional;

/**
 * Repository class providing CRUD operations and parameterised queries
 * for {@link TeamEntity}.
 */
public class TeamRepository {
    /**
     * Persists a new team (and its coach if present) in a transaction.
     *
     * @param team the team to persist; must not be {@code null}
     * @return the managed team entity with its generated id
     */
    public TeamEntity save(TeamEntity team) {
        EntityManager entityManager = JPAUtil.getEntityManager();
        try {
            entityManager.getTransaction().begin();
            entityManager.persist(team);
            entityManager.getTransaction().commit();
            return team;
        } catch (Exception e) {
            entityManager.getTransaction().rollback();
            throw e;
        } finally {
            entityManager.close();
        }
    }

    // READ

    /**
     * Looks up a team by its primary key.
     *
     * @param id the team id
     * @return Optional wrapping the entity, or empty if absent
     */
    public Optional<TeamEntity> findById(Long id) {
        EntityManager entityManager = JPAUtil.getEntityManager();
        try {
            return Optional.ofNullable(entityManager.find(TeamEntity.class, id));
        } finally {
            entityManager.close();
        }
    }

    /**
     * Returns all teams sorted alphabetically by name.
     *
     * @return list of all teams
     */
    public List<TeamEntity> findAll() {
        EntityManager entityManager = JPAUtil.getEntityManager();
        try {
            return entityManager.createQuery("SELECT t FROM TeamEntity t ORDER BY t.name", TeamEntity.class)
                     .getResultList();
        } finally {
            entityManager.close();
        }
    }

    /**
     * Finds teams founded in or after the given year.
     *
     * @param year the minimum founding year (inclusive)
     * @return list of matching teams
     */
    public List<TeamEntity> findFoundedAfter(int year) {
        EntityManager entityManager = JPAUtil.getEntityManager();
        try {
            TypedQuery<TeamEntity> q = entityManager.createQuery(
                "SELECT t FROM TeamEntity t WHERE t.foundedYear >= :year ORDER BY t.foundedYear",
                TeamEntity.class
            );
            q.setParameter("year", year);
            return q.getResultList();
        } finally {
            entityManager.close();
        }
    }

    /**
     * Finds a team by its exact name.
     *
     * @param name the team name to search for
     * @return Optional wrapping the entity
     */
    public Optional<TeamEntity> findByName(String name) {
        EntityManager entityManager = JPAUtil.getEntityManager();
        try {
            List<TeamEntity> results = entityManager.createQuery(
                "SELECT t FROM TeamEntity t WHERE t.name = :name", TeamEntity.class
            ).setParameter("name", name).getResultList();
            return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
        } finally {
            entityManager.close();
        }
    }

    /**
     * Returns teams that have at least the given number of players registered.
     *
     * @param minPlayers minimum roster size
     * @return list of teams with a large enough squad
     */
    public List<TeamEntity> findTeamsWithMinPlayers(int minPlayers) {
        EntityManager entityManager = JPAUtil.getEntityManager();
        try {
            TypedQuery<TeamEntity> q = entityManager.createQuery(
                "SELECT t FROM TeamEntity t WHERE SIZE(t.players) >= :min",
                TeamEntity.class
            );
            q.setParameter("min", minPlayers);
            return q.getResultList();
        } finally {
            entityManager.close();
        }
    }

    // UPDATE

    /**
     * Updates the preferred formation of the team's coach.
     *
     * @param teamId    id of the team whose coach should be updated
     * @param formation new preferred formation string (e.g. "4-4-2")
     * @return the updated team, or empty Optional if not found
     */
    public Optional<TeamEntity> updateCoachFormation(Long teamId, String formation) {
        EntityManager entityManager = JPAUtil.getEntityManager();
        try {
            entityManager.getTransaction().begin();
            TeamEntity team = entityManager.find(TeamEntity.class, teamId);
            if (team == null || team.getCoach() == null) {
                entityManager.getTransaction().rollback();
                return Optional.empty();
            }
            team.getCoach().setPreferredFormation(formation);
            entityManager.getTransaction().commit();
            return Optional.of(team);
        } catch (Exception e) {
            entityManager.getTransaction().rollback();
            throw e;
        } finally {
            entityManager.close();
        }
    }

    /**
     * Adds a player to a team, maintaining both sides of the Many-to-Many relation.
     *
     * @param teamId   id of the team
     * @param playerId id of the player to add
     * @return the updated team, or empty Optional if either entity is not found
     */
    public Optional<TeamEntity> addPlayerToTeam(Long teamId, Long playerId) {
        EntityManager entityManager = JPAUtil.getEntityManager();
        try {
            entityManager.getTransaction().begin();
            TeamEntity team   = entityManager.find(TeamEntity.class, teamId);
            PlayerEntity player = entityManager.find(PlayerEntity.class, playerId);
            if (team == null || player == null) {
                entityManager.getTransaction().rollback();
                return Optional.empty();
            }
            team.addPlayer(player);
            entityManager.getTransaction().commit();
            return Optional.of(team);
        } catch (Exception e) {
            entityManager.getTransaction().rollback();
            throw e;
        } finally {
            entityManager.close();
        }
    }

    // DELETE

    /**
     * Deletes the team with the given id.
     *
     * @param id id of the team to delete
     * @return {@code true} if deleted, {@code false} if the team was not found
     */
    public boolean delete(Long id) {
        EntityManager entityManager = JPAUtil.getEntityManager();
        try {
            entityManager.getTransaction().begin();
            TeamEntity team = entityManager.find(TeamEntity.class, id);
            if (team == null) {
                entityManager.getTransaction().rollback();
                return false;
            }
            // Clear Many-to-Many join table entries
            team.getPlayers().forEach(p -> p.getTeams().remove(team));
            team.getPlayers().clear();
            entityManager.remove(team);
            entityManager.getTransaction().commit();
            return true;
        } catch (Exception e) {
            entityManager.getTransaction().rollback();
            throw e;
        } finally {
            entityManager.close();
        }
    }
}
