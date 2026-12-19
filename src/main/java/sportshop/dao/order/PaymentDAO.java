package sportshop.dao.order;

import jakarta.persistence.EntityManager;
import java.time.LocalDateTime;
import jakarta.persistence.LockModeType;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.NoResultException;

import sportshop.model.order.Payment;
import sportshop.util.DBUtil;
import static sportshop.dao.DaoSupport.*;

import java.util.List;

public class PaymentDAO {

    private static void applyStatus(Payment payment, String status) {
        if (status == null || status.isBlank()) throw new IllegalArgumentException("Missing payment status");
        if ("PAID".equals(status) && payment.getPaidAt() == null) payment.setPaidAt(LocalDateTime.now());
        payment.setPaymentStatus(status);
    }

    public static void insert(Payment payment) {
        write(em -> {
            applyStatus(payment, payment.getPaymentStatus());
            em.persist(payment);
            return null;
        });
    }

    public static void update(Payment payment) {
        write(em -> {
            Payment current = em.find(Payment.class, payment.getPaymentId(), LockModeType.PESSIMISTIC_WRITE);
            if (current == null || !current.getOrderId().equals(payment.getOrderId()))
                throw new IllegalArgumentException("Unknown payment or order mismatch");
            current.setPaymentMethod(payment.getPaymentMethod());
            current.setTransactionCode(payment.getTransactionCode());
            if (current.getPaidAt() == null && "PAID".equals(payment.getPaymentStatus()))
                current.setPaidAt(payment.getPaidAt());
            applyStatus(current, payment.getPaymentStatus());
            return null;
        });
    }

    public static Payment findByTransactionCode(String transactionCode) {
        if (transactionCode == null || transactionCode.isBlank()) return null;
        return read(em -> em.createQuery("SELECT p FROM Payment p WHERE p.transactionCode = :code", Payment.class)
                .setParameter("code", transactionCode.trim()).getSingleResultOrNull());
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
        return write(em -> {
            Payment current = em.find(Payment.class, paymentId, LockModeType.PESSIMISTIC_WRITE);
            if (current == null) return false;
            applyStatus(current, status);
            return true;
        });
    }
}
