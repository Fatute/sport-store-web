package sportshop.dao;

import jakarta.persistence.EntityManager;
import sportshop.util.DBUtil;
import java.util.function.Function;

public final class DaoSupport {
    private DaoSupport() {}

    public static <T> T read(Function<EntityManager, T> action) {
        try (var em = DBUtil.getEmFactory().createEntityManager()) {
            return action.apply(em);
        }
    }

    // Standalone DAO operations only. A multi-step service owns its transaction.
    public static <T> T write(Function<EntityManager, T> action) {
        return read(em -> {
            var tx = em.getTransaction();
            tx.begin();
            try {
                T result = action.apply(em);
                tx.commit();
                return result;
            } catch (RuntimeException e) {
                if (tx.isActive()) tx.rollback();
                throw e;
            }
        });
    }

    public static boolean exists(EntityManager em, String jpql, String id) {
        return !em.createQuery(jpql).setParameter("id", id).setMaxResults(1).getResultList().isEmpty();
    }
}
