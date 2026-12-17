package sportshop.dao.order;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Query;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.NoResultException;

import sportshop.model.order.Order;
import sportshop.util.DBUtil;

import java.util.List;

public class OrderDAO {

    public static void insert(Order order) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();

        try {
            trans.begin();

            em.persist(order);

            trans.commit();
        } catch (Exception e) {
            if (trans.isActive()) {
                trans.rollback();
            }
            throw new RuntimeException(
                    "Lỗi khi thêm Order: " + e.getMessage(), e
            );
        } finally {
            em.close();
        }
    }

    public static void update(Order order) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();

        try {
            trans.begin();

            em.merge(order);

            trans.commit();
        } catch (Exception e) {
            if (trans.isActive()) {
                trans.rollback();
            }
            throw new RuntimeException(
                    "Lỗi khi cập nhật Order: " + e.getMessage(), e
            );
        } finally {
            em.close();
        }
    }

    public static Order findById(String orderId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();

        try {
            return em.find(Order.class, orderId);
        } catch (Exception e) {
            throw new RuntimeException(
                    "Lỗi khi tìm Order theo ID: " + e.getMessage(), e
            );
        } finally {
            em.close();
        }
    }

    public static List<Order> findAll() {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();

        try {
            String query = "SELECT o FROM Order o";

            TypedQuery<Order> q = em.createQuery(query, Order.class);

            return q.getResultList();
        } catch (Exception e) {
            throw new RuntimeException(
                    "Lỗi khi lấy danh sách Order: " + e.getMessage(), e
            );
        } finally {
            em.close();
        }
    }

    public static List<Order> findByCustomerId(String customerId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();

        try {
            String query = "SELECT o FROM Order o " +
                    "WHERE o.customer.userId = :customerId";

            TypedQuery<Order> q = em.createQuery(query, Order.class);

            q.setParameter("customerId", customerId);

            return q.getResultList();
        } catch (Exception e) {
            throw new RuntimeException(
                    "Lỗi khi tìm Order theo Customer ID: " + e.getMessage(), e
            );
        } finally {
            em.close();
        }
    }

    public static List<Order> findByStatus(String status) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();

        try {
            String query = "SELECT o FROM Order o " +
                    "WHERE o.status = :status";

            TypedQuery<Order> q = em.createQuery(query, Order.class);

            q.setParameter("status", status);

            return q.getResultList();
        } catch (Exception e) {
            throw new RuntimeException(
                    "Lỗi khi tìm Order theo trạng thái: " + e.getMessage(), e
            );
        } finally {
            em.close();
        }
    }

    public static List<Order> findByCouponId(String couponId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();

        try {
            String query = "SELECT o FROM Order o " +
                    "WHERE o.coupon.couponId = :couponId";

            TypedQuery<Order> q = em.createQuery(query, Order.class);

            q.setParameter("couponId", couponId);

            return q.getResultList();
        } catch (Exception e) {
            throw new RuntimeException(
                    "Lỗi khi tìm Order theo Coupon ID: " + e.getMessage(), e
            );
        } finally {
            em.close();
        }
    }

    public static boolean updateStatus(String orderId, String status) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();

        try {
            trans.begin();

            String query = "UPDATE Order o " +
                    "SET o.status = :status " +
                    "WHERE o.orderId = :orderId";

            Query q = em.createQuery(query);

            q.setParameter("orderId", orderId);
            q.setParameter("status", status);

            int rows = q.executeUpdate();

            trans.commit();

            return rows > 0;
        } catch (Exception e) {
            if (trans.isActive()) {
                trans.rollback();
            }
            throw new RuntimeException(
                    "Lỗi khi cập nhật trạng thái Order: " + e.getMessage(), e
            );
        } finally {
            em.close();
        }
    }

    public static boolean cancelOrder(String orderId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();

        try {
            trans.begin();

            String query = "UPDATE Order o " +
                    "SET o.status = :newStatus " +
                    "WHERE o.orderId = :orderId " +
                    "AND o.status = :currentStatus";

            Query q = em.createQuery(query);

            q.setParameter("orderId", orderId);
            q.setParameter("newStatus", "CANCELLED");
            q.setParameter("currentStatus", "PENDING");

            int rows = q.executeUpdate();

            trans.commit();

            return rows > 0;
        } catch (Exception e) {
            if (trans.isActive()) {
                trans.rollback();
            }
            throw new RuntimeException(
                    "Lỗi khi hủy Order: " + e.getMessage(), e
            );
        } finally {
            em.close();
        }
    }

    public static Order findWithItems(String orderId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();

        try {
            String query = "SELECT DISTINCT o FROM Order o " +
                    "LEFT JOIN FETCH o.orderItems " +
                    "WHERE o.orderId = :orderId";

            TypedQuery<Order> q = em.createQuery(query, Order.class);

            q.setParameter("orderId", orderId);

            return q.getSingleResult();
        } catch (NoResultException e) {
            return null;
        } catch (Exception e) {
            throw new RuntimeException(
                    "Lỗi khi tìm Order cùng OrderItem: " + e.getMessage(), e
            );
        } finally {
            em.close();
        }
    }

    public static long countByStatus(String status) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();

        try {
            String query = "SELECT COUNT(o) FROM Order o " +
                    "WHERE o.status = :status";

            TypedQuery<Long> q = em.createQuery(query, Long.class);

            q.setParameter("status", status);

            return q.getSingleResult();
        } catch (Exception e) {
            throw new RuntimeException(
                    "Lỗi khi đếm Order theo trạng thái: " + e.getMessage(), e
            );
        } finally {
            em.close();
        }
    }
}