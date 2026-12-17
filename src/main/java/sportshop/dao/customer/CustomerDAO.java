package sportshop.dao.customer;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import sportshop.model.customer.Customer;
import sportshop.util.DBUtil;

import java.util.List;

public class CustomerDAO {

    public void insert(Customer customer) {
        EntityTransaction tx = null;
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            tx = em.getTransaction();
            tx.begin();
            em.persist(customer);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw new RuntimeException("Lỗi khi thêm Customer: " + e.getMessage(), e);
        }
    }

    public void update(Customer customer) {
        EntityTransaction tx = null;
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            tx = em.getTransaction();
            tx.begin();
            em.merge(customer);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw new RuntimeException("Lỗi khi cập nhật Customer: " + e.getMessage(), e);
        }
    }

//    /**
//     * Xóa Customer có điều kiện: không xóa nếu đã phát sinh đơn hàng (Order).
//     */
//    public boolean delete(String userId) {
//        if (userId == null) return false;
//
//        EntityTransaction tx = null;
//        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
//            tx = em.getTransaction();
//            tx.begin();
//
//            Customer customer = em.find(Customer.class, userId);
//            if (customer == null) {
//                tx.commit();
//                return false;
//            }
//
//            Long orderCount = em.createQuery(
//                            "SELECT COUNT(o) FROM Customer c JOIN c.orders o WHERE c.userId = :userId", Long.class)
//                    .setParameter("userId", userId)
//                    .getSingleResult();
//            if (orderCount > 0) {
//                tx.commit();
//                return false;
//            }
//
//            em.remove(customer);
//            tx.commit();
//            return true;
//        } catch (RuntimeException e) {
//            if (tx != null && tx.isActive()) tx.rollback();
//            throw e;
//        }
//    }

    public Customer findById(String userId) {
        if (userId == null) return null;
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            return em.find(Customer.class, userId);
        }
    }

    public List<Customer> findAll() {
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            return em.createQuery("SELECT c FROM Customer c", Customer.class).getResultList();
        }
    }

    public List<Customer> searchByName(String keyword) {
        String pattern = "%" + (keyword == null ? "" : keyword.trim().toLowerCase()) + "%";
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            return em.createQuery(
                            "SELECT c FROM Customer c WHERE LOWER(c.fullName) LIKE :kw", Customer.class)
                    .setParameter("kw", pattern)
                    .getResultList();
        }
    }
}