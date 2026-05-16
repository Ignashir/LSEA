package org.example.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.example.entity.MatchEntity;
import org.example.entity.StadiumEntity;
import org.example.util.JPAUtil;

import java.util.List;
import java.util.Optional;

/**
 * Repository providing CRUD operations and parameterised queries for {@link MatchEntity}.
 */
public class MatchRepository {
    /**
     * Persists a new match, linking it to an existing stadium.
     *
     * @param match     the match entity to persist (stadium field must be set)
     * @return the managed match entity with its generated id
     */
    public MatchEntity save(MatchEntity match) {
        EntityManager entityManager = JPAUtil.getEntityManager();
        try {
            entityManager.getTransaction().begin();
            entityManager.persist(match);
            entityManager.getTransaction().commit();
            return match;
        } catch (Exception e) {
            entityManager.getTransaction().rollback();
            throw e;
        } finally {
            entityManager.close();
        }
    }
    /**
     * Finds a match by primary key.
     *
     * @param id the match id
     * @return Optional wrapping the entity
     */
    public Optional<MatchEntity> findById(Long id) {
        EntityManager entityManager = JPAUtil.getEntityManager();
        try {
            return Optional.ofNullable(entityManager.find(MatchEntity.class, id));
        } finally {
            entityManager.close();
        }
    }

    /**
     * Returns all matches ordered by date descending (most recent first).
     *
     * @return full list of matches
     */
    public List<MatchEntity> findAll() {
        EntityManager entityManager = JPAUtil.getEntityManager();
        try {
            return entityManager.createQuery(
                "SELECT m FROM MatchEntity m ORDER BY m.date DESC", MatchEntity.class
            ).getResultList();
        } finally {
            entityManager.close();
        }
    }

    /**
     * Finds all matches in which the given team participated (as host or guest).
     *
     * @param teamName name of the team
     * @return list of matches involving that team
     */
    public List<MatchEntity> findByTeam(String teamName) {
        EntityManager entityManager = JPAUtil.getEntityManager();
        try {
            TypedQuery<MatchEntity> q = entityManager.createQuery(
                "SELECT m FROM MatchEntity m WHERE m.host = :team OR m.guest = :team ORDER BY m.date DESC",
                MatchEntity.class
            );
            q.setParameter("team", teamName);
            return q.getResultList();
        } finally {
            entityManager.close();
        }
    }

    /**
     * Finds matches played on a specific date.
     *
     * @param date date string in ISO format (yyyy-MM-dd)
     * @return list of matches on that date
     */
    public List<MatchEntity> findByDate(String date) {
        EntityManager entityManager = JPAUtil.getEntityManager();
        try {
            TypedQuery<MatchEntity> q = entityManager.createQuery(
                "SELECT m FROM MatchEntity m WHERE m.date = :date", MatchEntity.class
            );
            q.setParameter("date", date);
            return q.getResultList();
        } finally {
            entityManager.close();
        }
    }

    /**
     * Finds all matches with a total goal count above the given threshold.
     *
     * @param minGoals minimum combined goals (hostPoints + guestPoints)
     * @return list of high-scoring matches
     */
    public List<MatchEntity> findHighScoringMatches(int minGoals) {
        EntityManager entityManager = JPAUtil.getEntityManager();
        try {
            TypedQuery<MatchEntity> q = entityManager.createQuery(
                "SELECT m FROM MatchEntity m WHERE (m.hostPoints + m.guestPoints) >= :minGoals " +
                "ORDER BY (m.hostPoints + m.guestPoints) DESC",
                MatchEntity.class
            );
            q.setParameter("minGoals", minGoals);
            return q.getResultList();
        } finally {
            entityManager.close();
        }
    }

    //UPDATE

    /**
     * Updates the final score of a match.
     *
     * @param id          id of the match
     * @param hostPoints  final goals for the host
     * @param guestPoints final goals for the guest
     * @return the updated entity, or EntityManagerpty Optional if not found
     */
    public Optional<MatchEntity> updateScore(Long id, int hostPoints, int guestPoints) {
        EntityManager entityManager = JPAUtil.getEntityManager();
        try {
            entityManager.getTransaction().begin();
            MatchEntity match = entityManager.find(MatchEntity.class, id);
            if (match == null) {
                entityManager.getTransaction().rollback();
                return Optional.empty();
            }
            match.setHostPoints(hostPoints);
            match.setGuestPoints(guestPoints);
            entityManager.getTransaction().commit();
            return Optional.of(match);
        } catch (Exception e) {
            entityManager.getTransaction().rollback();
            throw e;
        } finally {
            entityManager.close();
        }
    }

    //DELETE

    /**
     * Deletes the match with the given id.
     *
     * @param id the match id
     * @return {@code true} if deleted, {@code false} if not found
     */
    public boolean delete(Long id) {
        EntityManager entityManager = JPAUtil.getEntityManager();
        try {
            entityManager.getTransaction().begin();
            MatchEntity match = entityManager.find(MatchEntity.class, id);
            if (match == null) {
                entityManager.getTransaction().rollback();
                return false;
            }
            entityManager.remove(match);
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
