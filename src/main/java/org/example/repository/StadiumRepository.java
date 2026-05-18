package org.example.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.example.entity.StadiumEntity;
import org.example.util.JPAUtil;

import java.util.List;
import java.util.Optional;

/**
 * Repository class providing CRUD operations and parameterised queries
 * for {@link StadiumEntity}.
 */
public class StadiumRepository {
    /**
     * Persists a new {@link StadiumEntity} inside a transaction.
     *
     * @param stadium the stadium to save; must not be {@code null}
     * @return the managed (persisted) stadium with its generated {@code id}
     */
    public StadiumEntity save(StadiumEntity stadium) {
        EntityManager entityManager = JPAUtil.getEntityManager();
        try {
            entityManager.getTransaction().begin();
            entityManager.persist(stadium);
            entityManager.getTransaction().commit();
            return stadium;
        } catch (Exception e) {
            entityManager.getTransaction().rollback();
            throw e;
        } finally {
            entityManager.close();
        }
    }

    // READ

    /**
     * Finds a stadium by its surrogate primary key.
     *
     * @param id the stadium id
     * @return an {@link Optional} containing the entity, or empty if not found
     */
    public Optional<StadiumEntity> findById(Long id) {
        EntityManager entityManager = JPAUtil.getEntityManager();
        try {
            return Optional.ofNullable(entityManager.find(StadiumEntity.class, id));
        } finally {
            entityManager.close();
        }
    }

    /**
     * Returns all stadiums ordered alphabetically by name.
     *
     * @return list of all stadiums (may be empty)
     */
    public List<StadiumEntity> findAll() {
        EntityManager entityManager = JPAUtil.getEntityManager();
        try {
            return entityManager.createQuery("SELECT s FROM StadiumEntity s ORDER BY s.name", StadiumEntity.class)
                     .getResultList();
        } finally {
            entityManager.close();
        }
    }

    /**
     * Finds all stadiums whose capacity is greater than or equal to the given minimum.
     *
     * @param minCapacity minimum capacity threshold (inclusive)
     * @return list of matching stadiums
     */
    public List<StadiumEntity> findByMinCapacity(int minCapacity) {
        EntityManager entityManager = JPAUtil.getEntityManager();
        try {
            TypedQuery<StadiumEntity> q = entityManager.createQuery(
                "SELECT s FROM StadiumEntity s WHERE s.capacity >= :minCap ORDER BY s.capacity DESC",
                StadiumEntity.class
            );
            q.setParameter("minCap", minCapacity);
            return q.getResultList();
        } finally {
            entityManager.close();
        }
    }

    /**
     * Finds all stadiums located in a given city (case-insensitive).
     *
     * @param city the city name to filter by
     * @return list of stadiums in that city
     */
    public List<StadiumEntity> findByCity(String city) {
        EntityManager entityManager = JPAUtil.getEntityManager();
        try {
            TypedQuery<StadiumEntity> q = entityManager.createQuery(
                "SELECT s FROM StadiumEntity s WHERE LOWER(s.address.city) = LOWER(:city)",
                StadiumEntity.class
            );
            q.setParameter("city", city);
            return q.getResultList();
        } finally {
            entityManager.close();
        }
    }

    // UPDATE

    /**
     * Updates an existing stadium's capacity.
     *
     * @param id          id of the stadium to update
     * @param newCapacity the new capacity value
     * @return the updated entity, or an empty Optional if not found
     */
    public Optional<StadiumEntity> updateCapacity(Long id, int newCapacity) {
        EntityManager entityManager = JPAUtil.getEntityManager();
        try {
            entityManager.getTransaction().begin();
            StadiumEntity stadium = entityManager.find(StadiumEntity.class, id);
            if (stadium == null) {
                entityManager.getTransaction().rollback();
                return Optional.empty();
            }
            stadium.setCapacity(newCapacity);
            entityManager.getTransaction().commit();
            return Optional.of(stadium);
        } catch (Exception e) {
            entityManager.getTransaction().rollback();
            throw e;
        } finally {
            entityManager.close();
        }
    }

    // DELETE

    /**
     * Deletes the stadium with the given id.
     *
     * @param id id of the stadium to delete
     * @return {@code true} if the entity existed and was deleted, {@code false} otherwise
     */
    public boolean delete(Long id) {
        EntityManager entityManager = JPAUtil.getEntityManager();
        try {
            entityManager.getTransaction().begin();
            StadiumEntity stadium = entityManager.find(StadiumEntity.class, id);
            if (stadium == null) {
                entityManager.getTransaction().rollback();
                return false;
            }
            entityManager.remove(stadium);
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
