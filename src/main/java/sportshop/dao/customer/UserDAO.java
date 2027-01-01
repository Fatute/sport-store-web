package sportshop.dao.customer;

import jakarta.persistence.EntityTransaction;
import jakarta.persistence.EntityManager;
import sportshop.model.User;
import sportshop.util.DBUtil;

public class UserDAO {
    private static void save(User user, boolean insert) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            Long duplicates = em.createQuery("SELECT COUNT(u) FROM User u WHERE LOWER(TRIM(u.email)) = LOWER(TRIM(:email)) "
                    + "AND u.userId <> :id", Long.class)
                    .setParameter("email", user.getEmail()).setParameter("id", user.getUserId()).getSingleResult();
            if (duplicates > 0) throw new IllegalArgumentException("Email already registered");
            if (insert) em.persist(user);
            else em.merge(user);
            trans.commit();
        } catch (RuntimeException e) {
            if (trans.isActive()) trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public static void insert(User user) { save(user, true); }
    public static void update(User user) { save(user, false); }

    public static User findById(String userId) {
        if (userId == null) return null;
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            return em.find(User.class, userId);
        }
    }

    public static User findByEmail(String email) {
        if (email == null) return null;
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            return em.createQuery(
                            "SELECT u FROM User u WHERE LOWER(TRIM(u.email)) = LOWER(:email)", User.class)
                    .setParameter("email", email.trim())
                    .getResultStream()
                    .findFirst()
                    .orElse(null);
        }
    }

    public static boolean existsByEmail(String email) {
        if (email == null) return false;
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            Long count = em.createQuery(
                            "SELECT COUNT(u) FROM User u WHERE LOWER(TRIM(u.email)) = LOWER(:email)", Long.class)
                    .setParameter("email", email.trim())
                    .getSingleResult();
            return count > 0;
        }
    }

    public static boolean updatePassword(String userId, String expectedHash, String newPasswordHash) {
        if (userId == null || newPasswordHash == null) return false;

        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            User user = em.find(User.class, userId);
            if (user == null) {
                trans.rollback();
                return false;
            }
            // Một phiên khác có thể đã đổi mật khẩu sau khi gửi OTP.
            if (expectedHash != null) {
                em.refresh(user, jakarta.persistence.LockModeType.PESSIMISTIC_WRITE);
                if (!expectedHash.equals(user.getPasswordHash())) {
                    trans.rollback();
                    return false;
                }
            }
            user.setPasswordHash(newPasswordHash);
            trans.commit();
            return true;
        } catch (RuntimeException e) {
            if (trans.isActive()) trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }
}
