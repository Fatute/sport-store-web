package sportshop.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import sportshop.model.customer.Customer;
import sportshop.util.DBUtil;

import java.util.List;

public class CustomerDAO {

    public Customer insert(Customer customer) {
        EntityManager em = DBUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            insert(em, customer);
            tx.commit();
            return customer;
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public Customer insert(EntityManager em, Customer customer) {
        em.persist(customer);
        return customer;
    }

    public Customer update(Customer customer) {
        EntityManager em = DBUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Customer updated = update(em, customer);
            tx.commit();
            return updated;
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public Customer update(EntityManager em, Customer customer) {
        return em.merge(customer);
    }

    /**
     * Xóa Customer có điều kiện: không xóa nếu đã phát sinh đơn hàng (Order).
     */
    public boolean delete(String userId) {
        EntityManager em = DBUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            boolean deleted = delete(em, userId);
            tx.commit();
            return deleted;
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public boolean delete(EntityManager em, String userId) {
        Customer customer = em.find(Customer.class, userId);
        if (customer == null) {
            return false;
        }
        Long orderCount = em.createQuery(
                        "SELECT COUNT(o) FROM Customer c JOIN c.orders o WHERE c.userId = :userId", Long.class)
                .setParameter("userId", userId)
                .getSingleResult();
        if (orderCount > 0) {
            return false;
        }
        em.remove(customer);
        return true;
    }

    public Customer findById(String userId) {
        try (EntityManager em = DBUtil.getEntityManager()) {
            return findById(em, userId);
        }
    }

    public Customer findById(EntityManager em, String userId) {
        return em.find(Customer.class, userId);
    }

    public List<Customer> findAll() {
        try (EntityManager em = DBUtil.getEntityManager()) {
            return findAll(em);
        }
    }

    public List<Customer> findAll(EntityManager em) {
        return em.createQuery("SELECT c FROM Customer c", Customer.class).getResultList();
    }

    public List<Customer> searchByName(String keyword) {
        try (EntityManager em = DBUtil.getEntityManager()) {
            return searchByName(em, keyword);
        }
    }

    public List<Customer> searchByName(EntityManager em, String keyword) {
        String pattern = "%" + (keyword == null ? "" : keyword.trim().toLowerCase()) + "%";
        return em.createQuery(
                        "SELECT c FROM Customer c WHERE LOWER(c.fullName) LIKE :kw", Customer.class)
                .setParameter("kw", pattern)
                .getResultList();
    }
}