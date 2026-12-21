package sportshop.dao.order;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.LockModeType;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.NoResultException;
import sportshop.dao.admin.InventoryLogDAO;
import sportshop.model.admin.InventoryLog;
import sportshop.model.cart.CartItem;
import sportshop.model.cart.CartItemId;
import sportshop.model.order.Order;
import sportshop.model.order.OrderItem;
import sportshop.model.order.Payment;
import sportshop.util.DBUtil;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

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

    // Lưu đơn, trừ kho, tạo COD và xóa các dòng đã mua trong cùng giao dịch.
    public static void placeOrder(Order order, Payment payment, String cartId, List<InventoryLog> logs) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            em.persist(order);
            em.persist(payment);
            for (InventoryLog log : logs) {
                String variantId = log.getVariantId();

                CartItemId id = new CartItemId(cartId, variantId);

                CartItem item = em.find(CartItem.class, id, LockModeType.PESSIMISTIC_WRITE);

                if (item == null
                        || item.getQuantity() != -(long) log.getQuantityChange()
                        || !("ORDER:" + order.getOrderId()).equals(log.getNote())) {

                    throw new IllegalStateException("Giỏ hàng hoặc thông tin xuất kho đã thay đổi");
                }
                InventoryLogDAO.deductForOrder(em, log);
                item.getCart().getCartItems().remove(item);
            }
            trans.commit();
        } catch (RuntimeException e) {
            if (trans.isActive()) trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public static void update(Order order) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            Order current = em.find(Order.class, order.getOrderId(), LockModeType.PESSIMISTIC_WRITE);
            if (current == null || !java.util.Objects.equals(current.getStatus(), order.getStatus()))
                throw new IllegalStateException("Use updateStatus to change order status");
            if ("DRAFT".equals(current.getStatus())) {
                current.setAddressId(order.getAddressId());
                current.setCoupon(order.getCoupon());
                current.setNote(order.getNote());
                current.setTotalAmount(order.getTotalAmount());
            } else if ("PENDING".equals(current.getStatus())) {
                current.setNote(order.getNote());
            } else {
                throw new IllegalStateException("Order is locked");
            }
            trans.commit();
        } catch (RuntimeException e) {
            if (trans.isActive()) trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public static boolean delete(String orderId) {
        if (orderId == null) return false;
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            Order order = em.find(Order.class, orderId, LockModeType.PESSIMISTIC_WRITE);
            if (order == null || !"DRAFT".equals(order.getStatus())
                    || !em.createQuery("SELECT p.paymentId FROM Payment p WHERE p.orderId = :id")
                        .setParameter("id", orderId).setMaxResults(1).getResultList().isEmpty()) {
                trans.rollback();
                return false;
            }
            order.getOrderItems().forEach(em::remove);
            order.getOrderItems().clear();
            em.remove(order);
            trans.commit();
            return true;
        } catch (RuntimeException e) {
            if (trans.isActive()) trans.rollback();
            throw e;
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
        return updateStatus(orderId, status, List.of());
    }

    private static boolean updateStatus(String orderId, String status, List<InventoryLog> refunds) {
        if (orderId == null || status == null) return false;
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            Order order = em.find(Order.class, orderId, LockModeType.PESSIMISTIC_WRITE);
            if (order == null || order.getStatus() == null) {
                trans.rollback();
                return false;
            }
            boolean allowed = switch (order.getStatus()) {
                case "DRAFT" -> status.equals("PENDING");
                case "PENDING" -> status.equals("CANCELLED") || status.equals("CONFIRMED") || status.equals("COMPLETED");
                case "CONFIRMED" -> status.equals("SHIPPING") || status.equals("COMPLETED");
                case "SHIPPING" -> status.equals("COMPLETED");
                default -> false;
            };
            if (!allowed) {
                trans.rollback();
                return false;
            }

            if ("CANCELLED".equals(status)) {
                restoreOrderStock(em, order, refunds);
            }

            order.setStatus(status);
            trans.commit();
            return true;
        } catch (RuntimeException e) {
            if (trans.isActive()) trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    // Dùng giao dịch của updateStatus sau khi đã khóa đơn hàng.
    private static void restoreOrderStock(EntityManager em, Order order, List<InventoryLog> refunds) {
        if (!"PENDING".equals(order.getStatus()) || refunds == null || refunds.isEmpty()) {
            throw new IllegalStateException("Không đủ thông tin để hủy và hoàn kho");
        }

        String orderId = order.getOrderId();
        long paid = em.createQuery("""
                SELECT COUNT(p) FROM Payment p
                WHERE p.orderId = :id AND p.paymentStatus = 'PAID'
                """, Long.class)
                .setParameter("id", orderId)
                .getSingleResult();
        if (paid > 0) {
            throw new IllegalStateException("Không thể hủy đơn đã thanh toán");
        }

        Map<String, Integer> expected = new TreeMap<>();
        for (OrderItem item : order.getOrderItems()) {
            expected.merge(item.getVariantId(), item.getQuantity(), Math::addExact);
        }

        // Mỗi biến thể phải có đúng một dòng hoàn với đủ số lượng.
        Map<String, InventoryLog> byVariant = new TreeMap<>();
        for (InventoryLog refund : refunds) {
            String variantId = refund.getVariantId();
            if (byVariant.containsKey(variantId)
                    || !Objects.equals(expected.get(variantId), refund.getQuantityChange())) {
                throw new IllegalStateException("Dòng hoàn kho không khớp với đơn");
            }
            byVariant.put(variantId, refund);
        }
        if (!expected.keySet().equals(byVariant.keySet())) {
            throw new IllegalStateException("Thiếu biến thể cần hoàn kho");
        }

        // Khóa biến thể theo cùng thứ tự với lúc đặt hàng.
        for (InventoryLog refund : byVariant.values()) {
            InventoryLogDAO.restoreForOrder(em, orderId, refund);
        }
    }

    public static boolean cancelOrder(String orderId, List<InventoryLog> refunds) {
        return updateStatus(orderId, "CANCELLED", refunds);
    }

    public static boolean cancelOrder(String orderId) {
        return updateStatus(orderId, "CANCELLED");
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