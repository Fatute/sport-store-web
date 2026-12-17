package sportshop.dao.order;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;

import sportshop.model.order.OrderItem;
import sportshop.util.DBUtil;

import java.util.List;

public class OrderItemDAO {

    public static void insert(OrderItem orderItem) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();

        try {
            trans.begin();

            em.persist(orderItem);

            trans.commit();
        } catch (Exception e) {
            if (trans.isActive()) {
                trans.rollback();
            }
            throw new RuntimeException(
                    "Lỗi khi thêm OrderItem: " + e.getMessage(), e
            );
        } finally {
            em.close();
        }
    }

    public static void update(OrderItem orderItem) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();

        try {
            trans.begin();

            em.merge(orderItem);

            trans.commit();
        } catch (Exception e) {
            if (trans.isActive()) {
                trans.rollback();
            }
            throw new RuntimeException(
                    "Lỗi khi cập nhật OrderItem: " + e.getMessage(), e
            );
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
                    "WHERE oi.variant.variantId = :variantId";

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