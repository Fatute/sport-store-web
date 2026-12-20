package sportshop.dao.admin;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import sportshop.util.DBUtil;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.math.BigDecimal;
import java.util.Objects;

public class StatisticsDAO {

    public static List<Object[]> getPaidOrderRows(LocalDateTime start, LocalDateTime end) {
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            return em.createQuery("SELECT p.paidAt, o.orderId, o.totalAmount FROM Payment p JOIN p.order o "
                    + "WHERE o.status = 'COMPLETED' AND p.paymentStatus = 'PAID' "
                    + "AND p.paidAt >= :start AND p.paidAt < :end ORDER BY p.paidAt", Object[].class)
                    .setParameter("start", start).setParameter("end", end).getResultList();
        }
    }

    //Nhom tinh tong doanh thu
    //Tong doanh thu cua don hang da thanh toan
    public static double getTotalRevenue() {
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            String qString = "SELECT SUM(o.totalAmount) "
                    + "FROM Order o, Payment p "
                    + "WHERE o.orderId = p.orderId "
                    + "AND o.status = :orderStatus "
                    + "AND p.paymentStatus = :paymentStatus";
            TypedQuery<BigDecimal> q = em.createQuery(qString, BigDecimal.class);
            q.setParameter("orderStatus", "COMPLETED");
            q.setParameter("paymentStatus", "PAID");
            return Objects.requireNonNullElse(q.getSingleResult(), BigDecimal.ZERO).doubleValue();
        }
    }

    //Tinh toang doanh thu trong 1 ngay
    public static double getRevenueByDate(LocalDate date) {
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            LocalDateTime start = date.atStartOfDay(); //Tu 0h cua ngay ta truyen vao
            LocalDateTime end = date.plusDays(1).atStartOfDay(); //Den 0h ngay hom sau

            String qString = "SELECT SUM(o.totalAmount) "
                    + "FROM Order o, Payment p "
                    + "WHERE o.orderId = p.orderId "
                    + "AND o.status = :orderStatus "
                    + "AND p.paymentStatus = :paymentStatus "
                    + "AND p.paidAt >= :start AND p.paidAt < :end";
            TypedQuery<BigDecimal> q = em.createQuery(qString, BigDecimal.class);
            q.setParameter("orderStatus", "COMPLETED");
            q.setParameter("paymentStatus", "PAID");
            q.setParameter("start", start);
            q.setParameter("end", end);
            return Objects.requireNonNullElse(q.getSingleResult(), BigDecimal.ZERO).doubleValue();
        }
    }

    //Tong doanh thu cua 1 thang
    public static double getRevenueByMonth(int month, int year) {
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            LocalDateTime start = LocalDate.of(year, month, 1).atStartOfDay(); //Lay tu ngay 1 cua thang
            LocalDateTime end = start.plusMonths(1);//Cong them 1 thang

            String qString = "SELECT SUM(o.totalAmount) "
                    + "FROM Order o, Payment p "
                    + "WHERE o.orderId = p.orderId "
                    + "AND o.status = :orderStatus "
                    + "AND p.paymentStatus = :paymentStatus "
                    + "AND p.paidAt >= :start AND p.paidAt < :end";
            TypedQuery<BigDecimal> q = em.createQuery(qString, BigDecimal.class);
            q.setParameter("orderStatus", "COMPLETED");
            q.setParameter("paymentStatus", "PAID");
            q.setParameter("start", start);
            q.setParameter("end", end);
            return Objects.requireNonNullElse(q.getSingleResult(), BigDecimal.ZERO).doubleValue();
        }
    }


    //Tinh doanh thu trong 1 nam
    public static double getRevenueByYear(int year) {
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            LocalDateTime start = LocalDate.of(year, 1, 1).atStartOfDay();
            LocalDateTime end = start.plusYears(1);

            String qString = "SELECT SUM(o.totalAmount) "
                    + "FROM Order o, Payment p "
                    + "WHERE o.orderId = p.orderId "
                    + "AND o.status = :orderStatus "
                    + "AND p.paymentStatus = :paymentStatus "
                    + "AND p.paidAt >= :start AND p.paidAt < :end";
            TypedQuery<BigDecimal> q = em.createQuery(qString, BigDecimal.class);
            q.setParameter("orderStatus", "COMPLETED");
            q.setParameter("paymentStatus", "PAID");
            q.setParameter("start", start);
            q.setParameter("end", end);
            return Objects.requireNonNullElse(q.getSingleResult(), BigDecimal.ZERO).doubleValue();
        }
    }


    //Nhom thong ke so luong cac entity
    //Dem tong so don hang(moi status)
    public static long getTotalOrders() {
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            String qString = "SELECT COUNT(o) FROM Order o"; //dem so luong order
            TypedQuery<Long> q = em.createQuery(qString, Long.class);
            return q.getSingleResult();
        }
    }


    //Dem tong so don hang theo trang thai status
    public static long getOrdersByStatus(String status) {
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            String qString = "SELECT COUNT(o) FROM Order o WHERE o.status = :status";
            TypedQuery<Long> q = em.createQuery(qString, Long.class);
            q.setParameter("status", status);
            return q.getSingleResult();
        }
    }


    //Dem tong so khach hang da dang ky trong he thong
    public static long getTotalCustomers() {
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            String qString = "SELECT COUNT(c) FROM Customer c";
            TypedQuery<Long> q = em.createQuery(qString, Long.class);
            return q.getSingleResult();
        }
    }


    //Dem tong so san pham co trong cua hang
    public static long getTotalProducts() {
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            String qString = "SELECT COUNT(p) FROM Product p";
            TypedQuery<Long> q = em.createQuery(qString, Long.class);
            return q.getSingleResult();
        }
    }


    //Nhom san pham ban chay va tinh doanh thu theo category, brand
    //Lay so luong limit san pham ban chay nhat
    //Tra ve Object[]: [0] productId (String), [1] productName (String), [2] so luong (Long), [3] tong doanh thu (Double).
    public static List<Object[]> getTopSellingProducts(int limit) {
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            String qString = "SELECT pr.productId, pr.productName, SUM(oi.quantity), SUM(oi.quantity * oi.unitPrice) "
                    + "FROM OrderItem oi, Order o, ProductVariant pv, Product pr "
                    + "WHERE oi.order = o "
                    + "AND oi.variantId = pv.variantId "
                    + "AND pv.product = pr "
                    + "AND o.status = :orderStatus "
                    + "AND EXISTS (SELECT pay.paymentId FROM Payment pay WHERE pay.orderId = o.orderId AND pay.paymentStatus = 'PAID') "
                    + "GROUP BY pr.productId, pr.productName "
                    + "ORDER BY SUM(oi.quantity) DESC";
            TypedQuery<Object[]> q = em.createQuery(qString, Object[].class);
            q.setParameter("orderStatus", "COMPLETED");
            q.setMaxResults(limit);
            return q.getResultList();
        }
    }


    //Lay so luong limit variant ban chay nhat
    //Tra ve Object[]: [0] variantId (String), [1] sku (String), [2] size (String), [3] mau (String), [4] so luong (long).
    public static List<Object[]> getTopSellingVariants(int limit) {
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            String qString = "SELECT pv.variantId, pv.sku, pv.size, pv.color, SUM(oi.quantity) "
                    + "FROM OrderItem oi, Order o, ProductVariant pv "
                    + "WHERE oi.order = o "
                    + "AND oi.variantId = pv.variantId "
                    + "AND o.status = :orderStatus "
                    + "AND EXISTS (SELECT pay.paymentId FROM Payment pay WHERE pay.orderId = o.orderId AND pay.paymentStatus = 'PAID') "
                    + "GROUP BY pv.variantId, pv.sku, pv.size, pv.color "
                    + "ORDER BY SUM(oi.quantity) DESC";
            TypedQuery<Object[]> q = em.createQuery(qString, Object[].class);
            q.setParameter("orderStatus", "COMPLETED");
            q.setMaxResults(limit);
            return q.getResultList();
        }
    }


    //Tong doanh thu theo tung muc san pham
    //Tra ve Object[]: [0] categoryId (String), [1] categoryName (String), [2] Tong doanh thu (Double)
    // Gross item sales on paid orders, before discounts and shipping.
    public static List<Object[]> getRevenueByCategory() {
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            String qString = "SELECT c.categoryId, c.categoryName, COALESCE(SUM(oi.quantity * oi.unitPrice), 0.0) "
                    + "FROM OrderItem oi, Order o, ProductVariant pv, Product pr, Category c "
                    + "WHERE oi.order = o "
                    + "AND oi.variantId = pv.variantId "
                    + "AND pv.product = pr "
                    + "AND pr.category = c "
                    + "AND o.status = :orderStatus "
                    + "AND EXISTS (SELECT pay.paymentId FROM Payment pay WHERE pay.orderId = o.orderId AND pay.paymentStatus = 'PAID') "
                    + "GROUP BY c.categoryId, c.categoryName "
                    + "ORDER BY SUM(oi.quantity * oi.unitPrice) DESC";
            TypedQuery<Object[]> q = em.createQuery(qString, Object[].class);
            q.setParameter("orderStatus", "COMPLETED");
            return q.getResultList();
        }
    }


    //Tong doanh thu theo tung thuong hieu
    //Tra ve Object[]: [0] brandId (String), [1] brandName (String), [2] gross merchandise amount before discounts and shipping
    public static List<Object[]> getRevenueByBrand() {
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            String qString = "SELECT b.brandId, b.brandName, COALESCE(SUM(oi.quantity * oi.unitPrice), 0.0) "
                    + "FROM OrderItem oi, Order o, ProductVariant pv, Product pr, Brand b "
                    + "WHERE oi.order = o "
                    + "AND oi.variantId = pv.variantId "
                    + "AND pv.product = pr "
                    + "AND pr.brand = b "
                    + "AND o.status = :orderStatus "
                    + "AND EXISTS (SELECT pay.paymentId FROM Payment pay WHERE pay.orderId = o.orderId AND pay.paymentStatus = 'PAID') "
                    + "GROUP BY b.brandId, b.brandName "
                    + "ORDER BY SUM(oi.quantity * oi.unitPrice) DESC";
            TypedQuery<Object[]> q = em.createQuery(qString, Object[].class);
            q.setParameter("orderStatus", "COMPLETED");
            return q.getResultList();
        }
    }


    //Nhom quan ly ton kho
    //Do trong variant khong co stockQuantity nen la ta tinh so luong bang log
    //So luong toan kho cua 1 variant
    public static long getInventoryQuantity(String variantId) {
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            String qString = "SELECT COALESCE(SUM(i.quantityChange), 0) "
                    + "FROM InventoryLog i "
                    + "WHERE i.variantId = :variantId";
            TypedQuery<Long> q = em.createQuery(qString, Long.class);
            q.setParameter("variantId", variantId);
            return q.getSingleResult();
        }
    }


    //Lay danh sach cac variant co so luong <= threshold
    @SuppressWarnings("unchecked")
    public static List<Object[]> getLowStockProducts(int threshold) {
        String sql = """
                SELECT v.variant_id, v.sku, p.product_name, COALESCE(s.stock, 0)
                FROM product_variants v
                JOIN products p ON p.product_id = v.product_id
                LEFT JOIN (
                    SELECT variant_id, SUM(quantity_change) AS stock
                    FROM inventory_logs GROUP BY variant_id
                ) s ON s.variant_id = v.variant_id
                WHERE COALESCE(s.stock, 0) <= ?
                ORDER BY COALESCE(s.stock, 0), v.variant_id
                """;
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            return em.createNativeQuery(sql).setParameter(1, threshold).getResultList();
        }
    }
}
