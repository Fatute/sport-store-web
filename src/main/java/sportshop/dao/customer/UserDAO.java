package sportshop.dao.customer;

import jakarta.persistence.EntityManager;
import static sportshop.dao.DaoSupport.*;
import sportshop.model.User;
import sportshop.util.DBUtil;

public class UserDAO {

    private void save(User user, boolean insert) {
        if (user.getEmail() == null || user.getEmail().isBlank())
            throw new IllegalArgumentException("Missing email");
        user.setEmail(user.getEmail().trim().toLowerCase(java.util.Locale.ROOT));
        write(em -> {
            Long duplicates = em.createQuery("SELECT COUNT(u) FROM User u WHERE LOWER(TRIM(u.email)) = :email "
                    + "AND u.userId <> :id", Long.class)
                    .setParameter("email", user.getEmail()).setParameter("id", user.getUserId()).getSingleResult();
            if (duplicates > 0) throw new IllegalArgumentException("Email already registered");
            if (insert) em.persist(user);
            else em.merge(user);
            return null;
        });
    }

    public void insert(User user) { save(user, true); }
    public void update(User user) { save(user, false); }

    public boolean delete(String userId) {
        return deleteIfUnused(userId, User.class);
    }

    public boolean deleteIfUnused(String userId, Class<? extends User> type) {
        if (userId == null) return false;
        return write(em -> {
            User user = em.find(User.class, userId);
            if (!type.isInstance(user)
                    || exists(em, "SELECT o.orderId FROM Order o WHERE o.customer.userId = :id", userId)
                    || exists(em, "SELECT i.logId FROM InventoryLog i WHERE i.admin.userId = :id", userId)
                    || exists(em, "SELECT r.reviewId FROM Review r WHERE r.user.userId = :id", userId)
                    || exists(em, "SELECT c.cartId FROM Cart c WHERE c.customer.userId = :id", userId)
                    || exists(em, "SELECT a.addressId FROM Address a WHERE a.customer.userId = :id", userId))
                return false;
            em.remove(user);
            return true;
        });
    }

    public User findById(String userId) {
        if (userId == null) return null;
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            return em.find(User.class, userId);
        }
    }

    public User findByEmail(String email) {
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

    public boolean existsByEmail(String email) {
        if (email == null) return false;
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            Long count = em.createQuery(
                            "SELECT COUNT(u) FROM User u WHERE LOWER(TRIM(u.email)) = LOWER(:email)", Long.class)
                    .setParameter("email", email.trim())
                    .getSingleResult();
            return count > 0;
        }
    }

    public boolean updatePassword(String userId, String newPasswordHash) {
        if (userId == null || newPasswordHash == null) return false;

        return write(em -> {
            User user = em.find(User.class, userId);
            if (user == null) return false;
            user.setPasswordHash(newPasswordHash);
            return true;
        });
    }
}
