package sportshop.dao.admin;

import jakarta.persistence.EntityTransaction;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.TypedQuery;
import sportshop.model.admin.Admin;
import sportshop.model.admin.InventoryLog;
import sportshop.model.product.ProductVariant;
import sportshop.util.DBUtil;

import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.Date;

public class InventoryLogDAO {

    public static class NotFoundException extends IllegalStateException {

        public NotFoundException(String message) {
            super(message);
        }
    }

    public static class OutOfStockException extends IllegalStateException {

        public OutOfStockException(String message) {
            super(message);
        }
    }



    public static void insert(InventoryLog log) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            insert(em, log);
            trans.commit();
        } catch (RuntimeException e) {
            if (trans.isActive()) trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    // Khóa biến thể trước khi đọc tồn và ghi thay đổi.
    public static long adjustStock(String adminId, InventoryLog log) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            if (adminId != null) {
                Admin admin = findAdminById(em, adminId);
                if (admin == null) throw new NotFoundException("NOT_FOUND: Không tìm thấy admin " + adminId);
                log.setAdmin(admin);
            }
            ProductVariant variant = findVariantForUpdate(em, log.getVariantId());
            if (variant == null) throw new NotFoundException("NOT_FOUND: Không tìm thấy biến thể " + log.getVariantId());
            long currentStock = getTotalQuantityChange(em, log.getVariantId());
            long newStock = currentStock + log.getQuantityChange();
            if (newStock < 0) {
                throw new OutOfStockException("OUT_OF_STOCK: Số lượng vượt tồn kho");
            }
            insert(em, log);
            trans.commit();
            return newStock;
        } catch (RuntimeException e) {
            if (trans.isActive()) trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    // TV05 dùng chung giao dịch đang mở khi điều chỉnh, xuất hoặc hoàn kho.
    public static void insert(EntityManager em, InventoryLog log) {
        if (log.getCreatedAt() == null) log.setCreatedAt(new java.util.Date());
        em.persist(log);
    }

    public static ProductVariant findVariantForUpdate(EntityManager em, String variantId) {
        return em.find(ProductVariant.class, variantId, LockModeType.PESSIMISTIC_WRITE); // PESSIMISTIC_WRITE dung de khoa ban ghi(kieu critical session tranh viec dung dong thoi 1 ban ghi)
    }

    public static Admin findAdminById(EntityManager em, String adminId) {
        return em.find(Admin.class, adminId);
    }

    public static List<ProductVariant> findAllVariantsWithProduct() {
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            return em.createQuery("SELECT v FROM ProductVariant v LEFT JOIN FETCH v.product "
                    + "ORDER BY v.variantId", ProductVariant.class).getResultList();
        }
    }

    public static Map<String, Long> getAllStockMap() {
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            List<Object[]> rows = em.createQuery("SELECT l.variantId, SUM(l.quantityChange) "
                    + "FROM InventoryLog l GROUP BY l.variantId", Object[].class).getResultList();
            Map<String, Long> stock = new HashMap<>();
            for (Object[] row : rows) {
                stock.put((String) row[0], ((Number) row[1]).longValue());
            }
            return stock;
        }
    }

    public static List<InventoryLog> findLogs(String variantId, String action, int page, int size) {
        boolean byVariant = variantId != null && !variantId.isBlank();
        boolean byAction = action != null && !action.isBlank() && !"ALL".equalsIgnoreCase(action);
        String jpql = "SELECT l FROM InventoryLog l LEFT JOIN FETCH l.admin WHERE 1=1"
                + (byVariant ? " AND l.variantId = :variantId" : "")
                + (byAction ? " AND l.actionType = :action" : "")
                + " ORDER BY l.createdAt DESC, l.logId DESC";
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            TypedQuery<InventoryLog> query = em.createQuery(jpql, InventoryLog.class);
            if (byVariant) query.setParameter("variantId", variantId.trim());
            if (byAction) query.setParameter("action", action.trim().toUpperCase(java.util.Locale.ROOT));
            return query.setFirstResult(Math.multiplyExact(page - 1, size)).setMaxResults(size).getResultList();
        }
    }

    public static long countLogs(String variantId, String action) {
        boolean byVariant = variantId != null && !variantId.isBlank();
        boolean byAction = action != null && !action.isBlank() && !"ALL".equalsIgnoreCase(action);

        String jpql = "SELECT COUNT(l) FROM InventoryLog l WHERE 1=1"
                + (byVariant ? " AND l.variantId = :variantId" : "")
                + (byAction ? " AND l.actionType = :action" : "");

        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            TypedQuery<Long> query = em.createQuery(jpql, Long.class);

            if (byVariant) query.setParameter("variantId", variantId.trim());
            if (byAction) query.setParameter("action", action.trim().toUpperCase(java.util.Locale.ROOT));
            return query.getSingleResult();
        }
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
            return getTotalQuantityChange(em, variantId);
        }
    }

    public static long getTotalQuantityChange(EntityManager em, String variantId) {
        return em.createQuery("SELECT COALESCE(SUM(i.quantityChange), 0) FROM InventoryLog i "
                        + "WHERE i.variantId = :variantId", Long.class)
                .setParameter("variantId", variantId).getSingleResult();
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

    public static long getTotalImported(Date start, Date end) {
        long total = 0;
        for (long quantity : getImportedQuantityMap(start, end).values()) {
            total += quantity;
        }
        return total;
    }

    public static Map<String, Long> getImportedQuantityMap(Date start, Date end) {
        String jpql = "SELECT l.variantId, SUM(l.quantityChange) "
                + "FROM InventoryLog l "
                + "WHERE l.actionType = 'IMPORT' "
                + "AND l.quantityChange > 0 "
                + "AND l.admin IS NOT NULL "
                + "AND l.createdAt >= :start "
                + "AND l.createdAt < :end";
        return quantitiesByVariant(jpql, start, end, 1);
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

    public static long getTotalSoldQuantity(Date start, Date end) {
        long total = 0;
        for (long quantity : getSoldQuantityMap(start, end).values()) {
            total += quantity;
        }
        return total;
    }

    public static Map<String, Long> getSoldQuantityMap(Date start, Date end) {
        String jpql = "SELECT l.variantId, SUM(l.quantityChange) "
                + "FROM InventoryLog l "
                + "WHERE l.actionType = 'EXPORT' "
                + "AND l.quantityChange < 0 "
                + "AND l.admin IS NULL "
                + "AND l.createdAt >= :start "
                + "AND l.createdAt < :end "
                + "AND EXISTS ("
                + "SELECT o.orderId FROM Order o "
                + "WHERE l.note = CONCAT('ORDER:', o.orderId) "
                + "OR l.note = o.orderId"
                + ")";
        return quantitiesByVariant(jpql, start, end, -1);
    }

    private static Map<String, Long> quantitiesByVariant(String jpql, Date start, Date end, int sign) {
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            List<Object[]> rows = em.createQuery(jpql + " GROUP BY l.variantId", Object[].class)
                    .setParameter("start", start)
                    .setParameter("end", end)
                    .getResultList();
            Map<String, Long> quantities = new HashMap<>();
            for (Object[] row : rows) {
                quantities.put((String) row[0], sign * ((Number) row[1]).longValue());
            }
            return quantities;
        }
    }

    public static void deductForOrder(EntityManager em, String orderId, InventoryLog log) {
        if (!"EXPORT".equals(log.getActionType()) || log.getQuantityChange() >= 0
                || log.getAdmin() != null || !("ORDER:" + orderId).equals(log.getNote())) {
            throw new IllegalArgumentException("Log xuất kho không hợp lệ");
        }

        String variantId = log.getVariantId();
        if (findVariantForUpdate(em, variantId) == null) {
            throw new IllegalArgumentException("NOT_FOUND: Không tìm thấy biến thể");
        }

        // Trạng thái bán có thể thay đổi sau khi khách bấm đặt hàng.
        boolean active = em.createQuery(
                "SELECT v.product.active FROM ProductVariant v WHERE v.variantId = :id", Boolean.class)
                .setParameter("id", variantId)
                .getSingleResult();
        if (!active) throw new IllegalStateException("Sản phẩm đã ngừng bán");

        long stock = getTotalQuantityChange(em, variantId);
        if (stock < -(long) log.getQuantityChange()) {
            throw new IllegalStateException("OUT_OF_STOCK: Số lượng vượt tồn kho");
        }
        insert(em, log);
    }

    private static long getOutstandingQuantity(EntityManager em, String orderId,
                                               String variantId) {
        String jpql = """
                SELECT COALESCE(SUM(l.quantityChange), 0)
                FROM InventoryLog l
                WHERE l.variantId = :variantId AND l.admin IS NULL
                  AND ((l.actionType = 'EXPORT'
                        AND (l.note = :exportNote OR l.note = :oldNote))
                    OR (l.actionType = 'IMPORT' AND l.note = :restoreNote))
                """;

        long net = em.createQuery(jpql, Long.class)
                .setParameter("variantId", variantId)
                .setParameter("exportNote", "ORDER:" + orderId)
                .setParameter("oldNote", orderId)
                .setParameter("restoreNote", "CANCEL_ORDER:" + orderId)
                .getSingleResult();

        return -net;
    }

    public static void restoreForOrder(EntityManager em, String orderId, InventoryLog log) {
        if (!"IMPORT".equals(log.getActionType()) || log.getQuantityChange() <= 0
                || log.getAdmin() != null
                || !("CANCEL_ORDER:" + orderId).equals(log.getNote())) {
            throw new IllegalArgumentException("Log hoàn kho không hợp lệ");
        }

        String variantId = log.getVariantId();
        if (findVariantForUpdate(em, variantId) == null) {
            throw new IllegalArgumentException("NOT_FOUND: Không tìm thấy biến thể");
        }

        long remaining = getOutstandingQuantity(em, orderId, variantId);
        if (remaining != log.getQuantityChange()) {
            throw new IllegalStateException("Số lượng hoàn không khớp với lượng còn phải hoàn");
        }
        insert(em, log);
    }
}
