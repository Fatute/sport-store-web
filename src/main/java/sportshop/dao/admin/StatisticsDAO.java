package sportshop.dao.admin;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import sportshop.util.DBUtil;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class StatisticsDAO {

    //Nhom tinh tong doanh thu
    //Tong doanh thu cua don hang da thanh toan
    public static double getTotalRevenue() {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        String qString = "SELECT COALESCE(SUM(o.totalAmount), 0.0) "
                + "FROM Order o, Payment p "
                + "WHERE o.orderId = p.orderId "
                + "AND o.status = :orderStatus "
                + "AND p.paymentStatus = :paymentStatus";
        TypedQuery<Double> q = em.createQuery(qString, Double.class);
        q.setParameter("orderStatus", "COMPLETED");
        q.setParameter("paymentStatus", "PAID");
        try {
            return q.getSingleResult();
        } finally {
            em.close();
        }
    }

    //Tinh toang doanh thu trong 1 ngay
    public static double getRevenueByDate(LocalDate date) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        LocalDateTime start = date.atStartOfDay(); //Tu 0h cua ngay ta truyen vao
        LocalDateTime end = date.plusDays(1).atStartOfDay(); //Den 0h ngay hom sau

        String qString = "SELECT COALESCE(SUM(o.totalAmount), 0.0) "
                + "FROM Order o, Payment p "
                + "WHERE o.orderId = p.orderId "
                + "AND o.status = :orderStatus "
                + "AND p.paymentStatus = :paymentStatus "
                + "AND p.paidAt >= :start AND p.paidAt < :end";
        TypedQuery<Double> q = em.createQuery(qString, Double.class);
        q.setParameter("orderStatus", "COMPLETED");
        q.setParameter("paymentStatus", "PAID");
        q.setParameter("start", start);
        q.setParameter("end", end);
        try {
            return q.getSingleResult();
        } finally {
            em.close();
        }
    }

    //Tong doanh thu cua 1 thang
    public static double getRevenueByMonth(int month, int year) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        LocalDateTime start = LocalDate.of(year, month, 1).atStartOfDay(); //Lay tu ngay 1 cua thang
        LocalDateTime end = start.plusMonths(1);//Cong them 1 thang

        String qString = "SELECT COALESCE(SUM(o.totalAmount), 0.0) "
                + "FROM Order o, Payment p "
                + "WHERE o.orderId = p.orderId "
                + "AND o.status = :orderStatus "
                + "AND p.paymentStatus = :paymentStatus "
                + "AND p.paidAt >= :start AND p.paidAt < :end";
        TypedQuery<Double> q = em.createQuery(qString, Double.class);
        q.setParameter("orderStatus", "COMPLETED");
        q.setParameter("paymentStatus", "PAID");
        q.setParameter("start", start);
        q.setParameter("end", end);
        try {
            return q.getSingleResult();
        } finally {
            em.close();
        }
    }


    //Tinh doanh thu trong 1 nam
    public static double getRevenueByYear(int year) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        LocalDateTime start = LocalDate.of(year, 1, 1).atStartOfDay();
        LocalDateTime end = start.plusYears(1);

        String qString = "SELECT COALESCE(SUM(o.totalAmount), 0.0) "
                + "FROM Order o, Payment p "
                + "WHERE o.orderId = p.orderId "
                + "AND o.status = :orderStatus "
                + "AND p.paymentStatus = :paymentStatus "
                + "AND p.paidAt >= :start AND p.paidAt < :end";
        TypedQuery<Double> q = em.createQuery(qString, Double.class);
        q.setParameter("orderStatus", "COMPLETED");
        q.setParameter("paymentStatus", "PAID");
        q.setParameter("start", start);
        q.setParameter("end", end);
        try {
            return q.getSingleResult();
        } finally {
            em.close();
        }
    }


    //Nhom thong ke so luong cac entity
    //Dem tong so don hang(moi status)
    public static long getTotalOrders() {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        String qString = "SELECT COUNT(o) FROM Order o"; //dem so luong order
        TypedQuery<Long> q = em.createQuery(qString, Long.class);
        try {
            return q.getSingleResult();
        } finally {
            em.close();
        }
    }


    //Dem tong so don hang theo trang thai status
    public static long getOrdersByStatus(String status) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        String qString = "SELECT COUNT(o) FROM Order o WHERE o.status = :status";
        TypedQuery<Long> q = em.createQuery(qString, Long.class);
        q.setParameter("status", status);
        try {
            return q.getSingleResult();
        } finally {
            em.close();
        }
    }


    //Dem tong so khach hang da dang ky trong he thong
    public static long getTotalCustomers() {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        String qString = "SELECT COUNT(c) FROM Customer c";
        TypedQuery<Long> q = em.createQuery(qString, Long.class);
        try {
            return q.getSingleResult();
        } finally {
            em.close();
        }
    }


    //Dem tong so san pham co trong cua hang
    public static long getTotalProducts() {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        String qString = "SELECT COUNT(p) FROM Product p";
        TypedQuery<Long> q = em.createQuery(qString, Long.class);
        try {
            return q.getSingleResult();
        } finally {
            em.close();
        }
    }


    //Nhom san pham ban chay va tinh doanh thu theo category, brand
    //Lay so luong limit san pham ban chay nhat
    //Tra ve Object[]: [0] productId (String), [1] productName (String), [2] so luong (Long), [3] tong doanh thu (Double).
    public static List<Object[]> getTopSellingProducts(int limit) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        String qString = "SELECT pr.productId, pr.productName, SUM(oi.quantity), SUM(oi.quantity * oi.unitPrice) "
                + "FROM OrderItem oi, Order o, ProductVariant pv, Product pr "
                + "WHERE oi.orderId = o.orderId "
                + "AND oi.variantId = pv.variantId "
                + "AND pv.productId = pr.productId "
                + "AND o.status = :orderStatus "
                + "GROUP BY pr.productId, pr.productName "
                + "ORDER BY SUM(oi.quantity) DESC";
        TypedQuery<Object[]> q = em.createQuery(qString, Object[].class);
        q.setParameter("orderStatus", "COMPLETED");
        q.setMaxResults(limit);
        try {
            return q.getResultList();
        } finally {
            em.close();
        }
    }


    //Lay so luong limit variant ban chay nhat
    //Tra ve Object[]: [0] variantId (String), [1] sku (String), [2] size (String), [3] mau (String), [4] so luong (long).
    public static List<Object[]> getTopSellingVariants(int limit) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        String qString = "SELECT pv.variantId, pv.sku, pv.size, pv.color, SUM(oi.quantity) "
                + "FROM OrderItem oi, Order o, ProductVariant pv "
                + "WHERE oi.orderId = o.orderId "
                + "AND oi.variantId = pv.variantId "
                + "AND o.status = :orderStatus "
                + "GROUP BY pv.variantId, pv.sku, pv.size, pv.color "
                + "ORDER BY SUM(oi.quantity) DESC";
        TypedQuery<Object[]> q = em.createQuery(qString, Object[].class);
        q.setParameter("orderStatus", "COMPLETED");
        q.setMaxResults(limit);
        try {
            return q.getResultList();
        } finally {
            em.close();
        }
    }


    //Tong doanh thu theo tung muc san pham
    //Tra ve Object[]: [0] categoryId (String), [1] categoryName (String), [2] Tong doanh thu (Double)
    public static List<Object[]> getRevenueByCategory() {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        String qString = "SELECT c.categoryId, c.categoryName, COALESCE(SUM(oi.quantity * oi.unitPrice), 0.0) "
                + "FROM OrderItem oi, Order o, ProductVariant pv, Product pr, Category c "
                + "WHERE oi.orderId = o.orderId "
                + "AND oi.variantId = pv.variantId "
                + "AND pv.productId = pr.productId "
                + "AND pr.categoryId = c.categoryId "
                + "AND o.status = :orderStatus "
                + "GROUP BY c.categoryId, c.categoryName "
                + "ORDER BY SUM(oi.quantity * oi.unitPrice) DESC";
        TypedQuery<Object[]> q = em.createQuery(qString, Object[].class);
        q.setParameter("orderStatus", "COMPLETED");
        try {
            return q.getResultList();
        } finally {
            em.close();
        }
    }


    //Tong doanh thu theo tung thuong hieu
    //Tra ve Object[]: [0] brandId (String), [1] brandName (String), [2] size (String)
    public static List<Object[]> getRevenueByBrand() {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        String qString = "SELECT b.brandId, b.brandName, COALESCE(SUM(oi.quantity * oi.unitPrice), 0.0) "
                + "FROM OrderItem oi, Order o, ProductVariant pv, Product pr, Brand b "
                + "WHERE oi.orderId = o.orderId "
                + "AND oi.variantId = pv.variantId "
                + "AND pv.productId = pr.productId "
                + "AND pr.brandId = b.brandId "
                + "AND o.status = :orderStatus "
                + "GROUP BY b.brandId, b.brandName "
                + "ORDER BY SUM(oi.quantity * oi.unitPrice) DESC";
        TypedQuery<Object[]> q = em.createQuery(qString, Object[].class);
        q.setParameter("orderStatus", "COMPLETED");
        try {
            return q.getResultList();
        } finally {
            em.close();
        }
    }


    //Nhom quan ly ton kho
    //Do trong variant khong co stockQuantity nen la ta tinh so luong bang log
    //So luong toan kho cua 1 variant
    public static long getInventoryQuantity(String variantId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        String qString = "SELECT COALESCE(SUM(i.quantityChange), 0) "
                + "FROM InventoryLog i "
                + "WHERE i.variantId = :variantId";
        TypedQuery<Long> q = em.createQuery(qString, Long.class);
        q.setParameter("variantId", variantId);
        try {
            return q.getSingleResult();
        } finally {
            em.close();
        }
    }


    //Lay danh sach cac variant co so luong <= threshold
    public static List<Object[]> getLowStockProducts(int threshold) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        String qString = "SELECT pv.variantId, pv.sku, pr.productName, COALESCE(SUM(i.quantityChange), 0) "
                + "FROM InventoryLog i, ProductVariant pv, Product pr "
                + "WHERE i.variantId = pv.variantId "
                + "AND pv.productId = pr.productId "
                + "GROUP BY pv.variantId, pv.sku, pr.productName "
                + "HAVING COALESCE(SUM(i.quantityChange), 0) <= :threshold "
                + "ORDER BY COALESCE(SUM(i.quantityChange), 0) ASC";
        TypedQuery<Object[]> q = em.createQuery(qString, Object[].class);
        q.setParameter("threshold", (long) threshold);
        try {
            return q.getResultList();
        } finally {
            em.close();
        }
    }
}
