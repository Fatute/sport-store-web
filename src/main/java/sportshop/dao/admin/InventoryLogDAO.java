package sportshop.dao.admin;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;
import sportshop.model.admin.InventoryLog;
import sportshop.util.DBUtil;

import java.util.List;

public class InventoryLogDAO {
    public static void insert(InventoryLog log) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            em.persist(log);
            trans.commit();
        } catch (Exception e) {
            e.printStackTrace();
            if(trans.isActive()) {
                trans.rollback();
            }
        } finally {
            em.close();
        }
    }

    public static InventoryLog findById(String logId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        InventoryLog log = null;
        try {
            log = em.find(InventoryLog.class, logId);
            return log;
        } finally {
            em.close();
        }
    }

    public static List<InventoryLog> findAll() {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        String qString = "Select i IventoryLog from InventoryLog i ORDER BY i.createdAt DESC";
        TypedQuery<InventoryLog> query = em.createQuery(qString, InventoryLog.class);
        List<InventoryLog> logs = null;
        try {
            logs = query.getResultList();
            return logs;
        } finally{
            em.close();
        }
    }

    public static List<InventoryLog> findByVariantId(String variantId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        String qString = "SELECT i FROM InventoryLog i "
                + "WHERE i.variantId = :variantId "
                + "ORDER BY i.createdAt DESC";

        TypedQuery<InventoryLog> query = em.createQuery(qString, InventoryLog.class);
        query.setParameter("variantId", variantId);
        try {
            return query.getResultList();
        } finally{
            em.close();
        }
    }

    public static List<InventoryLog> findByAdminId(String adminId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        String qString = "SELECT i FROM InventoryLog i "
                + "WHERE i.admin.userId = :adminId "
                + "ORDER BY i.createdAt DESC";
        TypedQuery<InventoryLog> q = em.createQuery(qString, InventoryLog.class);
        q.setParameter("adminId", adminId);
        try {
            return q.getResultList();
        } finally {
            em.close();
        }
    }

    public static List<InventoryLog> findByActionType(String actionType) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        String qString = "SELECT i FROM InventoryLog i "
                + "WHERE i.actionType = :actionType "
                + "ORDER BY i.createdAt DESC";
        TypedQuery<InventoryLog> q = em.createQuery(qString, InventoryLog.class);
        q.setParameter("actionType", actionType);
        try {
            return q.getResultList();
        } finally {
            em.close();
        }
    }

    public static long getTotalQuantityChange(String variantId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        String qString = "SELECT COALESCE(SUM(i.quantityChange), 0) FROM InventoryLog i " //COALESCE tra ve 0 neu null
                + "WHERE i.variantId = :variantId";
        TypedQuery<Long> q = em.createQuery(qString, Long.class);
        q.setParameter("variantId", variantId);
        try {
            return q.getSingleResult();
        } finally {
            em.close();
        }
    }

    //Tong nhap kho
    public static long getTotalImported(String variantId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        String qString = "SELECT COALESCE(SUM(i.quantityChange), 0) FROM InventoryLog i " //COALESCE tra ve 0 neu null
                + "WHERE i.variantId = :variantId AND i.quantityChange > 0";
        TypedQuery<Long> q = em.createQuery(qString, Long.class);
        q.setParameter("variantId", variantId);
        try {
            return q.getSingleResult();
        } finally {
            em.close();
        }
    }

    //Tong xuat kho
    public static long getTotalExported(String variantId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        String qString = "SELECT COALESCE(SUM(-i.quantityChange), 0) FROM InventoryLog i " //COALESCE tra ve 0 neu null, -i de tra ve so duong vi xuat kho la so am
                + "WHERE i.variantId = :variantId AND i.quantityChange < 0";
        TypedQuery<Long> q = em.createQuery(qString, Long.class);
        q.setParameter("variantId", variantId);
        try {
            return q.getSingleResult();
        } finally {
            em.close();
        }
    }
}
