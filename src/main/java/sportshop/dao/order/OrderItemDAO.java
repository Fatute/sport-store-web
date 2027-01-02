package sportshop.dao.order;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import sportshop.model.order.OrderItem;
import sportshop.util.DBUtil;

import java.util.List;

public class OrderItemDAO {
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
}