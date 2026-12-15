package sportshop.util;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public class DBUtil {
    private static final EntityManagerFactory emf = Persistence.createEntityManagerFactory("sportshop");

    public static EntityManager getEntityManager() {
        return emf.createEntityManager();
    }
}
