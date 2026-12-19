package sportshop.dao.customer;

import jakarta.persistence.EntityManager;
import sportshop.model.customer.Customer;
import sportshop.util.DBUtil;

import java.util.List;

public class CustomerDAO {

    private final UserDAO users = new UserDAO();

    public void insert(Customer account) { users.insert(account); }
    public void update(Customer account) { users.update(account); }
    public boolean delete(String userId) { return users.deleteIfUnused(userId, Customer.class); }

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