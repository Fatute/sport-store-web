package sportshop.util;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public final class DBUtil {
    private static final String PERSISTENCE_UNIT_NAME = "sportshopPU";
    private static volatile EntityManagerFactory emf;

    private DBUtil() {
    }

    public static EntityManagerFactory getEmFactory() {
        if (emf == null || !emf.isOpen()) {
            synchronized (DBUtil.class) {
                if (emf == null || !emf.isOpen()) {
                    emf = Persistence.createEntityManagerFactory(PERSISTENCE_UNIT_NAME);
                }
            }
        }
        return emf;
    }

    public static EntityManager getEntityManager() {
        return getEmFactory().createEntityManager();
    }

    public static void close() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }
}