package sportshop.dao.customer;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import sportshop.model.User;
import sportshop.util.DBUtil;

public class UserDAO {

    public void insert(User user) {
        EntityTransaction tx = null;
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            tx = em.getTransaction();
            tx.begin();
            em.persist(user);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw new RuntimeException("Lỗi khi thêm User: " + e.getMessage(), e);
        }
    }

    public void update(User user) {
        EntityTransaction tx = null;
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            tx = em.getTransaction();
            tx.begin();
            em.merge(user);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw new RuntimeException("Lỗi khi cập nhật User: " + e.getMessage(), e);
        }
    }

//    /**
//     * Xóa User có điều kiện: không xóa nếu Customer đã có Order hoặc Admin đã có InventoryLog.
//     */
//    public boolean delete(String userId) {
//        if (userId == null) return false;
//
//        EntityTransaction tx = null;
//        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
//            tx = em.getTransaction();
//            tx.begin();
//
//            User user = em.find(User.class, userId);
//            if (user == null) {
//                tx.commit();
//                return false;
//            }
//
//            if (user instanceof Customer) {
//                Long orderCount = em.createQuery(
//                                "SELECT COUNT(o) FROM Customer c JOIN c.orders o WHERE c.userId = :userId", Long.class)
//                        .setParameter("userId", userId)
//                        .getSingleResult();
//                if (orderCount > 0) {
//                    tx.commit();
//                    return false;
//                }
//            } else if (user instanceof Admin) {
//                Long logCount = em.createQuery(
//                                "SELECT COUNT(l) FROM Admin a JOIN a.inventoryLogs l WHERE a.userId = :userId", Long.class)
//                        .setParameter("userId", userId)
//                        .getSingleResult();
//                if (logCount > 0) {
//                    tx.commit();
//                    return false;
//                }
//            }
//
//            em.remove(user);
//            tx.commit();
//            return true;
//        } catch (RuntimeException e) {
//            if (tx != null && tx.isActive()) tx.rollback();
//            throw e;
//        }
//    }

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
                            "SELECT u FROM User u WHERE LOWER(u.email) = LOWER(:email)", User.class)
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
                            "SELECT COUNT(u) FROM User u WHERE LOWER(u.email) = LOWER(:email)", Long.class)
                    .setParameter("email", email.trim())
                    .getSingleResult();
            return count > 0;
        }
    }

    public boolean updatePassword(String userId, String newPasswordHash) {
        if (userId == null || newPasswordHash == null) return false;

        EntityTransaction tx = null;
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            tx = em.getTransaction();
            tx.begin();

            User user = em.find(User.class, userId);
            if (user == null) {
                tx.commit();
                return false;
            }

            user.setPasswordHash(newPasswordHash);
            em.merge(user);
            tx.commit();
            return true;
        } catch (RuntimeException e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw e;
        }
    }
}