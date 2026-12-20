package sportshop.dao.customer;

import jakarta.persistence.EntityManager;
import sportshop.model.customer.Customer;
import sportshop.util.DBUtil;

import java.util.List;

public class CustomerDAO {

    public static void insert(Customer account) { UserDAO.insert(account); }
    public static void update(Customer account) { UserDAO.update(account); }
    public static boolean delete(String userId) { return UserDAO.deleteIfUnused(userId, Customer.class); }

    public static Customer findById(String userId) {
        if (userId == null) return null;
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            return em.find(Customer.class, userId);
        }
    }

    public static List<Customer> findAll() {
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            return em.createQuery("SELECT c FROM Customer c", Customer.class).getResultList();
        }
    }

    public static List<Customer> searchByName(String keyword) {
        String pattern = "%" + (keyword == null ? "" : keyword.trim().toLowerCase()) + "%";
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            return em.createQuery(
                            "SELECT c FROM Customer c WHERE LOWER(c.fullName) LIKE :kw", Customer.class)
                    .setParameter("kw", pattern)
                    .getResultList();
        }
    }
}
