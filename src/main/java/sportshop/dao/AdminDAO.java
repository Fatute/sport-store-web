package sportshop.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import sportshop.model.admin.Admin;
import sportshop.util.DBUtil;

import java.util.List;

public class AdminDAO {

    public Admin insert(Admin admin) {
        EntityManager em = DBUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            insert(em, admin);
            tx.commit();
            return admin;
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public Admin insert(EntityManager em, Admin admin) {
        em.persist(admin);
        return admin;
    }

    public Admin update(Admin admin) {
        EntityManager em = DBUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Admin updated = update(em, admin);
            tx.commit();
            return updated;
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public Admin update(EntityManager em, Admin admin) {
        return em.merge(admin);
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