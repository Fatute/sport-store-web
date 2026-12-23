package sportshop.dao.order;

import jakarta.persistence.EntityTransaction;
import jakarta.persistence.EntityManager;
import java.time.LocalDateTime;
import jakarta.persistence.LockModeType;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.NoResultException;

import sportshop.model.order.Order;
import sportshop.model.order.Payment;
import sportshop.util.DBUtil;

import java.util.List;

public class PaymentDAO {

    private static void applyStatus(Payment payment, String status) {
        if (status == null || status.isBlank()) throw new IllegalArgumentException("Missing payment status");
        if ("PAID".equals(status) && payment.getPaidAt() == null) payment.setPaidAt(LocalDateTime.now());
        payment.setPaymentStatus(status);
    }

    public static void insert(Payment payment) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            applyStatus(payment, payment.getPaymentStatus());
            em.persist(payment);
            trans.commit();
        } catch (RuntimeException e) {
            if (trans.isActive()) trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    // Khóa đơn trước thanh toán để tránh xác nhận và hủy cùng lúc.
    public static Payment confirmCodAndCompleteOrder(String orderId, String expectedStatus) {
        return confirmPayment(orderId, expectedStatus, "COD", "COMPLETED");
    }

    public static Payment confirmTransferAndOrder(String orderId) {
        return confirmPayment(orderId, "PENDING", "VIETQR", "CONFIRMED");
    }

    private static Payment confirmPayment(String orderId, String expectedStatus, String method, String nextStatus) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();

            Order order = em.find(Order.class, orderId, LockModeType.PESSIMISTIC_WRITE);
            if (order == null) {
                throw new IllegalArgumentException("Không tìm thấy đơn hàng");
            }
            if (!expectedStatus.equals(order.getStatus())) {
                throw new IllegalStateException("Trạng thái đơn hàng đã thay đổi");
            }

            Payment payment = em.createQuery(
                    "SELECT p FROM Payment p WHERE p.orderId = :orderId", Payment.class)
                    .setParameter("orderId", orderId)
                    .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                    .getSingleResultOrNull();

            if (payment == null || !method.equals(payment.getPaymentMethod())) {
                throw new IllegalStateException("Phương thức thanh toán không khớp");
            }
            if ("UNPAID".equals(payment.getPaymentStatus())) {
                applyStatus(payment, "PAID");
            } else if (!"PAID".equals(payment.getPaymentStatus())) {
                throw new IllegalStateException("Trạng thái thanh toán không hợp lệ");
            }

            order.setStatus(nextStatus);
            trans.commit();
            return payment;
        } catch (RuntimeException e) {
            if (trans.isActive()) trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public static void update(Payment payment) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            Payment current = em.find(Payment.class, payment.getPaymentId(), LockModeType.PESSIMISTIC_WRITE);
            if (current == null || !current.getOrderId().equals(payment.getOrderId()))
                throw new IllegalArgumentException("Unknown payment or order mismatch");
            current.setPaymentMethod(payment.getPaymentMethod());
            current.setTransactionCode(payment.getTransactionCode());
            if (current.getPaidAt() == null && "PAID".equals(payment.getPaymentStatus()))
                current.setPaidAt(payment.getPaidAt());
            applyStatus(current, payment.getPaymentStatus());
            trans.commit();
        } catch (RuntimeException e) {
            if (trans.isActive()) trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public static Payment findByTransactionCode(String transactionCode) {
        if (transactionCode == null || transactionCode.isBlank()) return null;
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            return em.createQuery("SELECT p FROM Payment p WHERE p.transactionCode = :code", Payment.class)
                    .setParameter("code", transactionCode.trim()).getSingleResultOrNull();
        }
    }

    public static Payment findById(String paymentId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();

        try {
            return em.find(Payment.class, paymentId);

        } catch (Exception e) {
            throw new RuntimeException(
                    "Lỗi khi tìm Payment theo ID: " + e.getMessage(), e
            );
        } finally {
            em.close();
        }
    }

    public static Payment findByOrderId(String orderId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();

        try {
            String query = "SELECT p FROM Payment p " +
                    "WHERE p.orderId = :orderId";

            TypedQuery<Payment> q = em.createQuery(query, Payment.class);

            q.setParameter("orderId", orderId);

            return q.getSingleResult();

        } catch (NoResultException e) {
            return null;
        } catch (Exception e) {
            throw new RuntimeException(
                    "Lỗi khi tìm Payment theo Order ID: " + e.getMessage(), e
            );
        } finally {
            em.close();
        }
    }

    public static List<Payment> findByStatus(String status) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();

        try {
            String query = "SELECT p FROM Payment p " +
                    "WHERE p.paymentStatus = :status";

            TypedQuery<Payment> q = em.createQuery(query, Payment.class);

            q.setParameter("status", status);

            return q.getResultList();

        } catch (Exception e) {
            throw new RuntimeException(
                    "Lỗi khi tìm Payment theo trạng thái: " + e.getMessage(), e
            );
        } finally {
            em.close();
        }
    }

    public static boolean updateStatus(String paymentId, String status) {
        if (paymentId == null) return false;
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            Payment current = em.find(Payment.class, paymentId, LockModeType.PESSIMISTIC_WRITE);
            if (current == null) {
                trans.rollback();
                return false;
            }
            applyStatus(current, status);
            trans.commit();
            return true;
        } catch (RuntimeException e) {
            if (trans.isActive()) trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    static boolean hasPaidPayment(EntityManager em, String orderId) {
        return em.createQuery(
                "SELECT COUNT(p) FROM Payment p WHERE p.orderId = :id AND p.paymentStatus = 'PAID'", Long.class)
                .setParameter("id", orderId)
                .getSingleResult() > 0;
    }
}
