package sportshop.dao.order;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import sportshop.util.DBUtil;
import sportshop.model.order.Coupon;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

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
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            em.persist(coupon);
            trans.commit();
        } catch (RuntimeException e) {
            if (trans.isActive()) trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public static void update(Coupon coupon) {
        validate(coupon);
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            if (em.find(Coupon.class, coupon.getCouponId()) == null)
                throw new IllegalArgumentException("Coupon not found");
            em.merge(coupon);
            trans.commit();
        } catch (RuntimeException e) {
            if (trans.isActive()) trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public static boolean delete(String couponId) {
        if (couponId == null) return false;
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            Coupon coupon = em.find(Coupon.class, couponId);
            if (coupon == null || !em.createQuery("SELECT o.orderId FROM Order o WHERE o.coupon.couponId = :id")
                        .setParameter("id", couponId).setMaxResults(1).getResultList().isEmpty()) {
                trans.rollback();
                return false;
            }
            em.remove(coupon);
            trans.commit();
            return true;
        } catch (RuntimeException e) {
            if (trans.isActive()) trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public static Coupon findById(String couponId) {
        if (couponId == null) return null;
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            return em.find(Coupon.class, couponId);
        }
    }

    public static Coupon findByCode(String code) {
        if (code == null || code.isBlank()) return null;
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            return em.createQuery("SELECT c FROM Coupon c WHERE UPPER(c.code) = :code", Coupon.class)
                    .setParameter("code", code.trim().toUpperCase(Locale.ROOT)).getSingleResultOrNull();
        }
    }

    public static Coupon findByCode(EntityManager em, String code) {
        if (em == null || code == null || code.isBlank()) return null;
        return em.createQuery("SELECT c FROM Coupon c WHERE UPPER(c.code) = :code", Coupon.class)
                .setParameter("code", code.trim().toUpperCase(Locale.ROOT))
                .getSingleResultOrNull();
    }

    public static List<Coupon> findAll() {
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            return em.createQuery("SELECT c FROM Coupon c ORDER BY c.code", Coupon.class).getResultList();
        }
    }

    public static List<Coupon> findValidCoupons() {
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            return em.createQuery("SELECT c FROM Coupon c WHERE (c.createdAt IS NULL OR c.createdAt <= :now) "
                    + "AND (c.expiredAt IS NULL OR c.expiredAt > :now) ORDER BY c.code", Coupon.class)
                    .setParameter("now", LocalDateTime.now()).getResultList();
        }
    }

    public static List<Coupon> findExpiredCoupons() {
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            return em.createQuery("SELECT c FROM Coupon c WHERE c.expiredAt <= :now ORDER BY c.code", Coupon.class)
                    .setParameter("now", LocalDateTime.now()).getResultList();
        }
    }
}
