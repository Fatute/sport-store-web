package sportshop.dao.order;

import jakarta.persistence.EntityManager;
import sportshop.model.order.Coupon;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import static sportshop.dao.DaoSupport.*;

public class CouponDAO {
    private static void validate(Coupon coupon) {
        if (coupon.getCode() == null || coupon.getCode().isBlank())
            throw new IllegalArgumentException("Missing coupon code");
        coupon.setCode(coupon.getCode().trim().toUpperCase(Locale.ROOT));
        Double value = coupon.getDiscountValue();
        if (value == null || !Double.isFinite(value) || value <= 0
                || !("FIXED".equals(coupon.getDiscountType())
                || ("PERCENT".equals(coupon.getDiscountType()) && value <= 100)))
            throw new IllegalArgumentException("Invalid coupon discount");
        if (coupon.getCreatedAt() != null && coupon.getExpiredAt() != null
                && !coupon.getExpiredAt().isAfter(coupon.getCreatedAt()))
            throw new IllegalArgumentException("Invalid coupon dates");
    }

    public static void insert(Coupon coupon) {
        if (coupon.getCreatedAt() == null) coupon.setCreatedAt(LocalDateTime.now());
        validate(coupon);
        write(em -> { em.persist(coupon); return null; });
    }

    public static void update(Coupon coupon) {
        validate(coupon);
        write(em -> {
            if (em.find(Coupon.class, coupon.getCouponId()) == null)
                throw new IllegalArgumentException("Coupon not found");
            return em.merge(coupon);
        });
    }

    public static boolean delete(String couponId) {
        if (couponId == null) return false;
        return write(em -> {
            Coupon coupon = em.find(Coupon.class, couponId);
            if (coupon == null || exists(em, "SELECT o.orderId FROM Order o WHERE o.coupon.couponId = :id", couponId))
                return false;
            em.remove(coupon);
            return true;
        });
    }

    public static Coupon findById(String couponId) {
        return couponId == null ? null : read(em -> em.find(Coupon.class, couponId));
    }

    public static Coupon findByCode(String code) {
        if (code == null || code.isBlank()) return null;
        return read(em -> em.createQuery("SELECT c FROM Coupon c WHERE UPPER(c.code) = :code", Coupon.class)
                .setParameter("code", code.trim().toUpperCase(Locale.ROOT)).getSingleResultOrNull());
    }

    public static Coupon findByCode(EntityManager em, String code) {
        if (em == null || code == null || code.isBlank()) return null;
        return em.createQuery("SELECT c FROM Coupon c WHERE UPPER(c.code) = :code", Coupon.class)
                .setParameter("code", code.trim().toUpperCase(Locale.ROOT))
                .getSingleResultOrNull();
    }

    public static List<Coupon> findAll() {
        return read(em -> em.createQuery("SELECT c FROM Coupon c ORDER BY c.code", Coupon.class).getResultList());
    }

    public static List<Coupon> findValidCoupons() {
        return read(em -> em.createQuery("SELECT c FROM Coupon c WHERE (c.createdAt IS NULL OR c.createdAt <= :now) "
                + "AND (c.expiredAt IS NULL OR c.expiredAt > :now) ORDER BY c.code", Coupon.class)
                .setParameter("now", LocalDateTime.now()).getResultList());
    }

    public static List<Coupon> findExpiredCoupons() {
        return read(em -> em.createQuery("SELECT c FROM Coupon c WHERE c.expiredAt <= :now ORDER BY c.code", Coupon.class)
                .setParameter("now", LocalDateTime.now()).getResultList());
    }
}
