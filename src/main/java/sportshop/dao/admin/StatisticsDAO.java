package sportshop.dao.admin;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import sportshop.util.DBUtil;

import java.time.LocalDateTime;
import java.util.List;

public class StatisticsDAO {
    public static List<Object[]> getPaidOrderRows(LocalDateTime start, LocalDateTime end) {
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            return em.createQuery("SELECT p.paidAt, o.orderId, o.totalAmount, o.status FROM Payment p JOIN p.order o "
                    + "WHERE p.paymentStatus = 'PAID' "
                    + "AND p.paidAt >= :start AND p.paidAt < :end ORDER BY p.paidAt", Object[].class)
                    .setParameter("start", start).setParameter("end", end).getResultList();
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
}
