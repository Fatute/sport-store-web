package sportshop.dao.order;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.LockModeType;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.NoResultException;
import sportshop.dao.admin.InventoryLogDAO;
import sportshop.model.admin.InventoryLog;
import sportshop.model.cart.CartItem;
import sportshop.model.customer.Address;
import sportshop.dao.cart.CartDAO;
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
            order.setAddress(findOwnedAddress(em, order, order.getAddress(), false));
            em.persist(order);
            em.persist(payment);
            for (InventoryLog log : logs) {
                CartItem item = CartDAO.findForUpdate(em, cartId, log.getVariantId());
                if (item == null || item.getQuantity() != -(long) log.getQuantityChange()) {
                    throw new IllegalStateException("Giỏ hàng đã thay đổi");
                }
                InventoryLogDAO.deductForOrder(em, order.getOrderId(), log);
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

    private static Address findOwnedAddress(EntityManager em, Order order, Address requested, boolean allowNull) {
        if (requested == null) {
            if (allowNull) return null;
            throw new IllegalArgumentException("Thiếu địa chỉ giao hàng");
        }
        Address address = em.find(Address.class, requested.getAddressId(), LockModeType.PESSIMISTIC_WRITE);
        if (address == null || address.getCustomer() == null || order.getCustomer() == null
                || !Objects.equals(address.getCustomer().getUserId(), order.getCustomer().getUserId())) {
            throw new IllegalArgumentException("Địa chỉ không tồn tại hoặc không thuộc khách hàng");
        }
        return address;
    }

    public static void update(Order order) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            Order current = em.find(Order.class, order.getOrderId(), LockModeType.PESSIMISTIC_WRITE);
            if (current == null || !Objects.equals(current.getStatus(), order.getStatus()))
                throw new IllegalStateException("Use updateStatus to change order status");
            if ("DRAFT".equals(current.getStatus())) {
                current.setAddress(findOwnedAddress(em, current, order.getAddress(), true));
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
            return em.createQuery("SELECT o FROM Order o JOIN FETCH o.customer "
                            + "LEFT JOIN FETCH o.address a LEFT JOIN FETCH a.customer WHERE o.orderId = :id", Order.class)
                    .setParameter("id", orderId).getResultStream().findFirst().orElse(null);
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

    public static boolean updateStatus(String orderId, String oldStatus, String newStatus) {
        return updateStatus(orderId, oldStatus, newStatus, List.of());
    }

    public static boolean cancelOrder(String orderId, List<InventoryLog> refunds) {
        return updateStatus(orderId, "PENDING", "CANCELLED", refunds);
    }

    private static boolean updateStatus(String orderId, String oldStatus, String status,
                                        List<InventoryLog> refunds) {
        if (orderId == null || oldStatus == null || status == null) return false;
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            Order order = em.find(Order.class, orderId, LockModeType.PESSIMISTIC_WRITE);
            if (order == null || !oldStatus.equals(order.getStatus())) {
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
        if (refunds == null || refunds.isEmpty()) {
            throw new IllegalStateException("Thiếu thông tin hoàn kho");
        }
        String orderId = order.getOrderId();
        if (PaymentDAO.hasPaidPayment(em, orderId)) {
            throw new IllegalStateException("Không thể hủy đơn đã thanh toán");
        }

        Map<String, Integer> expected = new TreeMap<>();
        for (OrderItem item : order.getOrderItems()) {
            expected.merge(item.getVariantId(), item.getQuantity(), Math::addExact);
        }

        // Đối chiếu với đơn đã khóa trước khi ghi nhật ký hoàn kho.
        for (InventoryLog refund : refunds) {
            Integer quantity = expected.remove(refund.getVariantId());
            if (quantity == null || !quantity.equals(refund.getQuantityChange())) {
                throw new IllegalStateException("Dòng hoàn kho không khớp với đơn");
            }
        }
        if (!expected.isEmpty()) {
            throw new IllegalStateException("Thiếu biến thể cần hoàn kho");
        }
        for (InventoryLog refund : refunds) {
            InventoryLogDAO.restoreForOrder(em, orderId, refund);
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
