package sportshop.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import sportshop.model.admin.Admin;
import sportshop.util.DBUtil;

import java.util.List;

public class AdminDAO {

    public static void insert(Admin admin) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();

        try {
            trans.begin();
            em.persist(admin);
            trans.commit();
        } catch (Exception e) {
            if (trans.isActive()) {
                trans.rollback();
            }
            throw new RuntimeException(
                    "Lỗi khi thêm Admin: " + e.getMessage(), e
            );
        } finally {
            em.close();
        }
    }

    public static void insert(EntityManager em, Admin admin) {
        em.persist(admin);
    }

    public static void update(Admin admin) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();

        try {
            trans.begin();
            em.merge(admin);
            trans.commit();
        } catch (Exception e) {
            if (trans.isActive()) {
                trans.rollback();
            }
            throw new RuntimeException(
                    "Lỗi khi cập nhật Admin: " + e.getMessage(), e
            );
        } finally {
            em.close();
        }
    }

    public static void update(EntityManager em, Admin admin) {
        em.merge(admin);
    }

    /**
     * Xóa Admin có điều kiện: không xóa nếu đã có lịch sử InventoryLog.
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
        Admin admin = em.find(Admin.class, userId);
        if (admin == null) {
            return false;
        }
        Long logCount = em.createQuery(
                        "SELECT COUNT(l) FROM Admin a JOIN a.inventoryLogs l WHERE a.userId = :userId", Long.class)
                .setParameter("userId", userId)
                .getSingleResult();
        if (logCount > 0) {
            return false;
        }
        em.remove(admin);
        return true;
    }

    public Admin findById(String userId) {
        try (EntityManager em = DBUtil.getEntityManager()) {
            return findById(em, userId);
        }
    }

    public Admin findById(EntityManager em, String userId) {
        return em.find(Admin.class, userId);
    }

    public List<Admin> findAll() {
        try (EntityManager em = DBUtil.getEntityManager()) {
            return findAll(em);
        }
    }

    public List<Admin> findAll(EntityManager em) {
        return em.createQuery("SELECT a FROM Admin a", Admin.class).getResultList();
    }
}