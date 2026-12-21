package sportshop.dao.admin;

import jakarta.persistence.EntityManager;
import sportshop.dao.customer.UserDAO;
import sportshop.model.admin.Admin;
import sportshop.util.DBUtil;

import java.util.List;

public class AdminDAO {

    public static void insert(Admin account) { UserDAO.insert(account); }
    public static void update(Admin account) { UserDAO.update(account); }
    public static boolean delete(String userId) { return UserDAO.deleteIfUnused(userId, Admin.class); }

    public static Admin findById(String userId) {
        if (userId == null) return null;
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            return em.find(Admin.class, userId);
        }
    }

    public static List<Admin> findAll() {
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            return em.createQuery("SELECT a FROM Admin a", Admin.class).getResultList();
        }
    }
}
