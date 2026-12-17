package sportshop.dao.admin;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import sportshop.model.admin.Admin;
import sportshop.util.DBUtil;

import java.util.List;

public class AdminDAO {

    public void insert(Admin admin) {
        EntityTransaction tx = null;
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            tx = em.getTransaction();
            tx.begin();
            em.persist(admin);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw new RuntimeException("Lỗi khi thêm Admin: " + e.getMessage(), e);
        }
    }

    public void update(Admin admin) {
        EntityTransaction tx = null;
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            tx = em.getTransaction();
            tx.begin();
            em.merge(admin);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw new RuntimeException("Lỗi khi cập nhật Admin: " + e.getMessage(), e);
        }
    }

//    /**
//     * Xóa Admin có điều kiện: không xóa nếu đã có lịch sử InventoryLog.
//     */
//    public boolean delete(String userId) {
//        if (userId == null) return false;
//
//        EntityTransaction tx = null;
//        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
//            tx = em.getTransaction();
//            tx.begin();
//
//            Admin admin = em.find(Admin.class, userId);
//            if (admin == null) {
//                tx.commit();
//                return false;
//            }
//
//            Long logCount = em.createQuery(
//                            "SELECT COUNT(l) FROM Admin a JOIN a.inventoryLogs l WHERE a.userId = :userId", Long.class)
//                    .setParameter("userId", userId)
//                    .getSingleResult();
//            if (logCount > 0) {
//                tx.commit();
//                return false;
//            }
//
//            em.remove(admin);
//            tx.commit();
//            return true;
//        } catch (RuntimeException e) {
//            if (tx != null && tx.isActive()) tx.rollback();
//            throw e;
//        }
//    }

    public Admin findById(String userId) {
        if (userId == null) return null;
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            return em.find(Admin.class, userId);
        }
    }

    public List<Admin> findAll() {
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            return em.createQuery("SELECT a FROM Admin a", Admin.class).getResultList();
        }
    }
}