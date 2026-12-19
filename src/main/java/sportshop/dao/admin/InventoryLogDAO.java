package sportshop.dao.admin;

import jakarta.persistence.EntityManager;
import static sportshop.dao.DaoSupport.write;
import jakarta.persistence.TypedQuery;
import sportshop.model.admin.InventoryLog;
import sportshop.util.DBUtil;

import java.util.List;

public class InventoryLogDAO {
    public static void insert(InventoryLog log) {
        write(em -> {
            if (log.getCreatedAt() == null) log.setCreatedAt(new java.util.Date());
            em.persist(log);
            return null;
        });
    }

    public static InventoryLog findById(String logId) {
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            InventoryLog log = null;
            log = em.find(InventoryLog.class, logId);
            return log;
        }
    }

    public static List<InventoryLog> findAll() {
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            String qString = "SELECT i FROM InventoryLog i ORDER BY i.createdAt DESC";
            TypedQuery<InventoryLog> query = em.createQuery(qString, InventoryLog.class);
            List<InventoryLog> logs = null;
            logs = query.getResultList();
            return logs;
        }
    }

    public static List<InventoryLog> findByVariantId(String variantId) {
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            String qString = "SELECT i FROM InventoryLog i "
                    + "WHERE i.variantId = :variantId "
                    + "ORDER BY i.createdAt DESC";

            TypedQuery<InventoryLog> query = em.createQuery(qString, InventoryLog.class);
            query.setParameter("variantId", variantId);
            return query.getResultList();
        }
    }

    public static List<InventoryLog> findByAdminId(String adminId) {
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            String qString = "SELECT i FROM InventoryLog i "
                    + "WHERE i.admin.userId = :adminId "
                    + "ORDER BY i.createdAt DESC";
            TypedQuery<InventoryLog> q = em.createQuery(qString, InventoryLog.class);
            q.setParameter("adminId", adminId);
            return q.getResultList();
        }
    }

    public static List<InventoryLog> findByActionType(String actionType) {
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            String qString = "SELECT i FROM InventoryLog i "
                    + "WHERE i.actionType = :actionType "
                    + "ORDER BY i.createdAt DESC";
            TypedQuery<InventoryLog> q = em.createQuery(qString, InventoryLog.class);
            q.setParameter("actionType", actionType);
            return q.getResultList();
        }
    }

    public static long getTotalQuantityChange(String variantId) {
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            String qString = "SELECT COALESCE(SUM(i.quantityChange), 0) FROM InventoryLog i " //COALESCE tra ve 0 neu null
                    + "WHERE i.variantId = :variantId";
            TypedQuery<Long> q = em.createQuery(qString, Long.class);
            q.setParameter("variantId", variantId);
            return q.getSingleResult();
        }
    }

    //Tong nhap kho
    public static long getTotalImported(String variantId) {
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            String qString = "SELECT COALESCE(SUM(i.quantityChange), 0) FROM InventoryLog i " //COALESCE tra ve 0 neu null
                    + "WHERE i.variantId = :variantId AND i.quantityChange > 0";
            TypedQuery<Long> q = em.createQuery(qString, Long.class);
            q.setParameter("variantId", variantId);
            return q.getSingleResult();
        }
    }

    //Tong xuat kho
    public static long getTotalExported(String variantId) {
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            String qString = "SELECT COALESCE(SUM(-i.quantityChange), 0) FROM InventoryLog i " //COALESCE tra ve 0 neu null, -i de tra ve so duong vi xuat kho la so am
                    + "WHERE i.variantId = :variantId AND i.quantityChange < 0";
            TypedQuery<Long> q = em.createQuery(qString, Long.class);
            q.setParameter("variantId", variantId);
            return q.getSingleResult();
        }
    }
}
