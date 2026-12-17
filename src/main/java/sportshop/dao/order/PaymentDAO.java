package sportshop.dao.order;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Query;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.NoResultException;

import sportshop.model.order.Payment;
import sportshop.util.DBUtil;

import java.util.List;

public class PaymentDAO {

    public static void insert(Payment payment) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();

        try {
            trans.begin();

            em.persist(payment);

            trans.commit();
        } catch (Exception e) {
            if (trans.isActive()) {
                trans.rollback();
            }
            throw new RuntimeException(
                    "Lỗi khi thêm Payment: " + e.getMessage(), e
            );
        } finally {
            em.close();
        }
    }

    public static void update(Payment payment) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();

        try {
            trans.begin();

            em.merge(payment);

            trans.commit();
        } catch (Exception e) {
            if (trans.isActive()) {
                trans.rollback();
            }
            throw new RuntimeException(
                    "Lỗi khi cập nhật Payment: " + e.getMessage(), e
            );
        } finally {
            em.close();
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
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();

        try {
            trans.begin();

            String query = "UPDATE Payment p " +
                    "SET p.paymentStatus = :status " +
                    "WHERE p.paymentId = :paymentId";

            Query q = em.createQuery(query);

            q.setParameter("paymentId", paymentId);
            q.setParameter("status", status);

            int rows = q.executeUpdate();

            trans.commit();

            return rows > 0;

        } catch (Exception e) {
            if (trans.isActive()) {
                trans.rollback();
            }
            throw new RuntimeException(
                    "Lỗi khi cập nhật trạng thái Payment: " + e.getMessage(), e
            );
        } finally {
            em.close();
        }
    }
}