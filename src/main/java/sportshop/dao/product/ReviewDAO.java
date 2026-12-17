package sportshop.dao.product;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;
import sportshop.model.product.Review;
import sportshop.util.DBUtil;

import java.util.List;

public class ReviewDAO {
    private static void checkRating(int rating) {
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating phải nằm trong khoảng từ 1 đến 5");
        }
    }

    public static void insert(Review review) {
        if (review == null) {
            throw new IllegalArgumentException("Review không được null");
        }
        checkRating(review.getRating());

        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            em.persist(review);
            trans.commit();
        } catch (Exception e) {
            if (trans.isActive()) { trans.rollback(); }
            throw new RuntimeException("Lỗi khi thêm đánh giá: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    public static void update(Review review) {
        if (review == null) {
            throw new IllegalArgumentException("Review không được null");
        }
        checkRating(review.getRating());

        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            em.merge(review);
            trans.commit();
        } catch (Exception e) {
            if (trans.isActive()) { trans.rollback(); }
            throw new RuntimeException("Lỗi khi cập nhật đánh giá: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    public static Review findById(String reviewId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            return em.find(Review.class, reviewId);
        } finally {
            em.close();
        }
    }

    public static List<Review> findAll() {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            TypedQuery<Review> query = em.createQuery("SELECT r FROM Review r", Review.class);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    public static List<Review> findByProductId(String productId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            TypedQuery<Review> query = em.createQuery("SELECT r FROM Review r WHERE r.productId = :productId", Review.class);
            query.setParameter("productId", productId);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    public static List<Review> findByUserId(String userId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            TypedQuery<Review> query = em.createQuery("SELECT r FROM Review r WHERE r.userId = :userId", Review.class);
            query.setParameter("userId", userId);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    public static double getAverageRating(String productId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            TypedQuery<Double> query = em.createQuery("SELECT AVG(r.rating) FROM Review r WHERE r.productId = :productId", Double.class);
            query.setParameter("productId", productId);
            Double avg = query.getSingleResult();
            return avg != null ? avg : 0.0;
        } finally {
            em.close();
        }
    }

    public static long countByProductId(String productId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            TypedQuery<Long> query = em.createQuery("SELECT COUNT(r) FROM Review r WHERE r.productId = :productId", Long.class);
            query.setParameter("productId", productId);
            return query.getSingleResult();
        } finally {
            em.close();
        }
    }
}
