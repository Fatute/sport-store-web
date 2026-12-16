package sportshop.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import sportshop.model.User;
import sportshop.model.admin.Admin;
import sportshop.model.customer.Customer;
import sportshop.util.DBUtil;

public class UserDAO {

    public User insert(User user) {
        EntityManager em = DBUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            insert(em, user);
            tx.commit();
            return user;
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public User insert(EntityManager em, User user) {
        em.persist(user);
        return user;
    }

    public User update(User user) {
        EntityManager em = DBUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            User updated = update(em, user);
            tx.commit();
            return updated;
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public User update(EntityManager em, User user) {
        return em.merge(user);
    }

    /**
     * Xóa User có điều kiện: không xóa nếu Customer đã có Order hoặc Admin đã có InventoryLog.
     */
    public boolean delete(String userId) {
        EntityManager em = DBUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            boolean deleted = delete(em, userId);
            tx.commit();
            return deleted;
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public boolean delete(EntityManager em, String userId) {
        User user = em.find(User.class, userId);
        if (user == null) {
            return false;
        }
        if (user instanceof Customer) {
            Long orderCount = em.createQuery(
                            "SELECT COUNT(o) FROM Customer c JOIN c.orders o WHERE c.userId = :userId", Long.class)
                    .setParameter("userId", userId)
                    .getSingleResult();
            if (orderCount > 0) {
                return false;
            }
        } else if (user instanceof Admin) {
            Long logCount = em.createQuery(
                            "SELECT COUNT(l) FROM Admin a JOIN a.inventoryLogs l WHERE a.userId = :userId", Long.class)
                    .setParameter("userId", userId)
                    .getSingleResult();
            if (logCount > 0) {
                return false;
            }
        }
        em.remove(user);
        return true;
    }

    public User findById(String userId) {
        try (EntityManager em = DBUtil.getEntityManager()) {
            return findById(em, userId);
        }
    }

    public User findById(EntityManager em, String userId) {
        return em.find(User.class, userId);
    }

    public User findByEmail(String email) {
        try (EntityManager em = DBUtil.getEntityManager()) {
            return findByEmail(em, email);
        }
    }

    public User findByEmail(EntityManager em, String email) {
        if (email == null) return null;
        return em.createQuery(
                        "SELECT u FROM User u WHERE LOWER(u.email) = LOWER(:email)", User.class)
                .setParameter("email", email.trim())
                .getResultStream()
                .findFirst()
                .orElse(null);
    }

    public boolean existsByEmail(String email) {
        try (EntityManager em = DBUtil.getEntityManager()) {
            return existsByEmail(em, email);
        }
    }

    public boolean existsByEmail(EntityManager em, String email) {
        if (email == null) return false;
        Long count = em.createQuery(
                        "SELECT COUNT(u) FROM User u WHERE LOWER(u.email) = LOWER(:email)", Long.class)
                .setParameter("email", email.trim())
                .getSingleResult();
        return count > 0;
    }

    public boolean updatePassword(String userId, String newPasswordHash) {
        EntityManager em = DBUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            boolean updated = updatePassword(em, userId, newPasswordHash);
            tx.commit();
            return updated;
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public boolean updatePassword(EntityManager em, String userId, String newPasswordHash) {
        User user = em.find(User.class, userId);
        if (user == null) {
            return false;
        }
        user.setPasswordHash(newPasswordHash);
        em.merge(user);
        return true;
    }
}