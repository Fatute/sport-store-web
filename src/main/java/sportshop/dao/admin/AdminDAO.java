package sportshop.dao.admin;

import jakarta.persistence.EntityManager;
import sportshop.dao.customer.UserDAO;
import sportshop.model.admin.Admin;
import sportshop.util.DBUtil;

public class AdminDAO {
    public static void insert(Admin account) { UserDAO.insert(account); }

    public static Admin findById(String userId) {
        if (userId == null) return null;
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            return em.find(Admin.class, userId);
        }
    }
}
