package sportshop.dao.order;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;

import sportshop.model.order.Coupon;
import sportshop.util.DBUtil;

import java.time.LocalDateTime;
import java.util.List;

public class CouponDAO {
    public static void insert(Coupon coupon) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            em.persist(coupon);
            trans.commit();
        } catch (Exception e) {
            if (trans.isActive()) { trans.rollback(); }
            throw new RuntimeException("Lỗi khi thêm coupon" + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    public static void update(Coupon coupon) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            em.merge(coupon);
            trans.commit();
        } catch (Exception e) {
            if (trans.isActive()) { trans.rollback(); }
            throw new RuntimeException("Lỗi khi update coupon" + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    public static Coupon findById(String couponId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            return em.find(Coupon.class, couponId);
        } finally {
            em.close();
        }
    }

    public static Coupon findByCode(String code) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            TypedQuery<Coupon> query = em.createQuery("SELECT c FROM Coupon c WHERE UPPER(c.code) = UPPER(:code)", Coupon.class);
            query.setParameter("code", code);
            List<Coupon> result = query.getResultList();
            return result.isEmpty() ? null : result.get(0);
        } finally {
            em.close();
        }
    }

    public static List<Coupon> findAll() {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            TypedQuery<Coupon> query = em.createQuery("SELECT c FROM Coupon c",Coupon.class);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    public static List<Coupon> findValidCoupons() {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            LocalDateTime now = LocalDateTime.now();
            TypedQuery<Coupon> query = em.createQuery("SELECT c FROM Coupon c WHERE (c.createdAt IS NULL OR c.createdAt <= :now) AND (c.expiredAt IS NULL OR c.expiredAt >= :now)", Coupon.class);
            query.setParameter("now",now);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    public static List<Coupon> findExpiredCoupons() {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            LocalDateTime now = LocalDateTime.now();
            TypedQuery<Coupon> query = em.createQuery("SELECT c FROM Coupon c WHERE c.expiredAt IS NOT NULL AND c.expiredAt < :now", Coupon.class);
            query.setParameter("now", now);
            return query.getResultList();
        } finally {
            em.close();
        }
    }
}
