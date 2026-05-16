package org.example.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.example.entity.PlayerEntity;
import org.example.util.JPAUtil;

import java.util.List;
import java.util.Optional;

/**
 * Repository class providing CRUD operations and parameterised queries
 * for {@link PlayerEntity}.
 */
public class PlayerRepository {
    /**
     * Persists a new player entity inside a transaction.
     *
     * @param player the player to save; must not be {@code null}
     * @return the managed player with its generated id
     */
    public PlayerEntity save(PlayerEntity player) {
        EntityManager entityManager = JPAUtil.getEntityManager();
        try {
            entityManager.getTransaction().begin();
            entityManager.persist(player);
            entityManager.getTransaction().commit();
            return player;
        } catch (Exception e) {
            entityManager.getTransaction().rollback();
            throw e;
        } finally {
            entityManager.close();
        }
    }

    //READ

    /**
     * Finds a player by primary key.
     *
     * @param id the player id
     * @return Optional wrapping the entity
     */
    public Optional<PlayerEntity> findById(Long id) {
        EntityManager entityManager = JPAUtil.getEntityManager();
        try {
            return Optional.ofNullable(entityManager.find(PlayerEntity.class, id));
        } finally {
            entityManager.close();
        }
    }

    /**
     * Returns all players ordered alphabetically.
     *
     * @return full list of players
     */
    public List<PlayerEntity> findAll() {
        EntityManager entityManager = JPAUtil.getEntityManager();
        try {
            return entityManager.createQuery("SELECT p FROM PlayerEntity p ORDER BY p.name", PlayerEntity.class)
                     .getResultList();
        } finally {
            entityManager.close();
        }
    }

    /**
     * Finds all players with the given position.
     *
     * @param position playing position (e.g. "Goalkeeper")
     * @return list of matching players
     */
    public List<PlayerEntity> findByPosition(String position) {
        EntityManager entityManager = JPAUtil.getEntityManager();
        try {
            TypedQuery<PlayerEntity> q = entityManager.createQuery(
                "SELECT p FROM PlayerEntity p WHERE LOWER(p.position) = LOWER(:pos) ORDER BY p.name",
                PlayerEntity.class
            );
            q.setParameter("pos", position);
            return q.getResultList();
        } finally {
            entityManager.close();
        }
    }

    /**
     * Finds players whose age falls within the given inclusive range.
     *
     * @param minAge minimum age (inclusive)
     * @param maxAge maximum age (inclusive)
     * @return list of matching players
     */
    public List<PlayerEntity> findByAgeRange(int minAge, int maxAge) {
        EntityManager entityManager = JPAUtil.getEntityManager();
        try {
            TypedQuery<PlayerEntity> q = entityManager.createQuery(
                "SELECT p FROM PlayerEntity p WHERE p.age BETWEEN :minAge AND :maxAge ORDER BY p.age",
                PlayerEntity.class
            );
            q.setParameter("minAge", minAge);
            q.setParameter("maxAge", maxAge);
            return q.getResultList();
        } finally {
            entityManager.close();
        }
    }

    /**
     * Finds all players of a given nationality.
     *
     * @param nationality the nationality string to filter by
     * @return list of matching players
     */
    public List<PlayerEntity> findByNationality(String nationality) {
        EntityManager entityManager = JPAUtil.getEntityManager();
        try {
            TypedQuery<PlayerEntity> q = entityManager.createQuery(
                "SELECT p FROM PlayerEntity p WHERE LOWER(p.nationality) = LOWER(:nat)",
                PlayerEntity.class
            );
            q.setParameter("nat", nationality);
            return q.getResultList();
        } finally {
            entityManager.close();
        }
    }

    // UPDATE

    /**
     * Updates a player's jersey number.
     *
     * @param id        id of the player to update
     * @param newNumber the new jersey number
     * @return the updated entity, or Optional.empty() if not found
     */
    public Optional<PlayerEntity> updateNumber(Long id, int newNumber) {
        EntityManager entityManager = JPAUtil.getEntityManager();
        try {
            entityManager.getTransaction().begin();
            PlayerEntity player = entityManager.find(PlayerEntity.class, id);
            if (player == null) {
                entityManager.getTransaction().rollback();
                return Optional.empty();
            }
            player.setNumber(newNumber);
            entityManager.getTransaction().commit();
            return Optional.of(player);
        } catch (Exception e) {
            entityManager.getTransaction().rollback();
            throw e;
        } finally {
            entityManager.close();
        }
    }

    // DELETE

    /**
     * Deletes the player with the given id.
     *
     * @param id id of the player to delete
     * @return {@code true} if deleted, {@code false} if not found
     */
    public boolean delete(Long id) {
        EntityManager entityManager = JPAUtil.getEntityManager();
        try {
            entityManager.getTransaction().begin();
            PlayerEntity player = entityManager.find(PlayerEntity.class, id);
            if (player == null) {
                entityManager.getTransaction().rollback();
                return false;
            }
            // Detach from all teams to clean the join table
            player.getTeams().forEach(t -> t.getPlayers().remove(player));
            player.getTeams().clear();
            entityManager.remove(player);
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
