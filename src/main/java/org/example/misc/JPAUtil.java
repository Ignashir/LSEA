package org.example.util;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

/**
 * Utility class that manages the {@link EntityManagerFactory} lifecycle. Only one factory is created for the entire application, and it is shared across all repositories. Provides a method to obtain new {@link EntityManager} instances.
 */
public final class JPAUtil {
    private static final String PERSISTENCE_UNIT = "footballPU";
    private static final EntityManagerFactory FACTORY;

    static {
        FACTORY = Persistence.createEntityManagerFactory(PERSISTENCE_UNIT);
    }

    /** Private constructor — this is a pure utility class, not meant to be instantiated. */
    private JPAUtil() {}

    /**
     * Creates and returns a new {@link EntityManager} from the shared factory.
     * @return a fresh {@link EntityManager}
     */
    public static EntityManager getEntityManager() {
        return FACTORY.createEntityManager();
    }

    /**
     * Closes the shared {@link EntityManagerFactory}.
     */
    public static void close() {
        if (FACTORY != null && FACTORY.isOpen()) {
            FACTORY.close();
        }
    }
}
