package sportshop.dao.order;

import jakarta.persistence.EntityManager;
import sportshop.util.DBUtil;
import sportshop.model.order.Coupon;
import java.util.Locale;

public class CouponDAO {
    public static Coupon findByCode(String code) {
        if (code == null || code.isBlank()) return null;
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            return em.createQuery("SELECT c FROM Coupon c WHERE UPPER(c.code) = :code", Coupon.class)
                    .setParameter("code", code.trim().toUpperCase(Locale.ROOT)).getSingleResultOrNull();
        }
    }
}
