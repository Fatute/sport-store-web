package sportshop.dao.order;

import jakarta.persistence.EntityTransaction;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import sportshop.model.order.Order;
import jakarta.persistence.TypedQuery;

import sportshop.model.order.OrderItem;
import sportshop.util.DBUtil;

import java.util.List;

public class OrderItemDAO {

    private static boolean isDraft(EntityManager em, Order order) {
        if (order == null || order.getOrderId() == null) return false;
        Order current = em.find(Order.class, order.getOrderId(), LockModeType.PESSIMISTIC_WRITE);
        return current != null && "DRAFT".equals(current.getStatus());
    }

    private static void validate(OrderItem item) {
        if (item == null || item.getQuantity() < 1 || item.getVariantId() == null || item.getVariantId().isBlank()
                || !Double.isFinite(item.getUnitPrice()) || item.getUnitPrice() < 0)
            throw new IllegalArgumentException("Invalid order item");
    }

    public static void insert(OrderItem item) {
        validate(item);
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            if (!isDraft(em, item.getOrder())) throw new IllegalStateException("Order is not a draft");
            em.persist(item);
            trans.commit();
        } catch (RuntimeException e) {
            if (trans.isActive()) trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public static void update(OrderItem item) {
        validate(item);
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            OrderItem current = em.find(OrderItem.class, item.getOrderItemId());
            if (current == null || !isDraft(em, current.getOrder()) || item.getOrder() == null
                    || !current.getOrder().getOrderId().equals(item.getOrder().getOrderId()))
                throw new IllegalStateException("Cannot change this order item");
            current.setVariantId(item.getVariantId());
            current.setQuantity(item.getQuantity());
            current.setUnitPrice(item.getUnitPrice());
            trans.commit();
        } catch (RuntimeException e) {
            if (trans.isActive()) trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public static boolean delete(String orderItemId) {
        if (orderItemId == null) return false;
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            OrderItem item = em.find(OrderItem.class, orderItemId);
            if (item == null || !isDraft(em, item.getOrder())) {
                trans.rollback();
                return false;
            }
            em.remove(item);
            trans.commit();
            return true;
        } catch (RuntimeException e) {
            if (trans.isActive()) trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public static OrderItem findById(String orderItemId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();

        try {
            return em.find(OrderItem.class, orderItemId);
        } catch (Exception e) {
            throw new RuntimeException(
                    "Lỗi khi tìm OrderItem theo ID: " + e.getMessage(), e
            );
        } finally {
            em.close();
        }
    }

    public static List<OrderItem> findByOrderId(String orderId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();

        try {
            String query = "SELECT oi FROM OrderItem oi " +
                    "WHERE oi.order.orderId = :orderId";

            TypedQuery<OrderItem> q =
                    em.createQuery(query, OrderItem.class);

            q.setParameter("orderId", orderId);

            return q.getResultList();
        } catch (Exception e) {
            throw new RuntimeException(
                    "Lỗi khi tìm OrderItem theo Order ID: " + e.getMessage(), e
            );
        } finally {
            em.close();
        }
    }

    public static List<OrderItem> findByVariantId(String variantId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();

        try {
            String query = "SELECT oi FROM OrderItem oi " +
                    "WHERE oi.variantId = :variantId";

            TypedQuery<OrderItem> q =
                    em.createQuery(query, OrderItem.class);

            q.setParameter("variantId", variantId);

            return q.getResultList();
        } catch (Exception e) {
            throw new RuntimeException(
                    "Lỗi khi tìm OrderItem theo Variant ID: " + e.getMessage(), e
            );
        } finally {
            em.close();
        }
    }
}