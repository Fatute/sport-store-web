package sportshop.util;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public final class DBUtil {
    private static EntityManagerFactory emf = Persistence.createEntityManagerFactory("sportshopPU");

    static EntityManagerFactory getEmFactory() {
        return emf;
    }
}
