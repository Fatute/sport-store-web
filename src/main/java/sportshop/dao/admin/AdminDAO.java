package sportshop.dao.admin;

import jakarta.persistence.EntityManager;
import sportshop.dao.customer.UserDAO;
import sportshop.model.admin.Admin;
import sportshop.util.DBUtil;

import java.util.List;

public class AdminDAO {

    private final UserDAO users = new UserDAO();

    public void insert(Admin account) { users.insert(account); }
    public void update(Admin account) { users.update(account); }
    public boolean delete(String userId) { return users.deleteIfUnused(userId, Admin.class); }

    public Admin findById(String userId) {
        if (userId == null) return null;
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            return em.find(Admin.class, userId);
        }
    }

    public List<Admin> findAll() {
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            return em.createQuery("SELECT a FROM Admin a", Admin.class).getResultList();
        }
    }
}