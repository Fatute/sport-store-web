package sportshop.dao.product;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import sportshop.util.DBUtil;
import sportshop.model.product.Review;
import java.util.List;

public class ReviewDAO {
    private static void validate(Review review) {
        if (review == null) throw new IllegalArgumentException("Review must not be null");
        if (review.getRating() < 1 || review.getRating() > 5)
            throw new IllegalArgumentException("Rating must be between 1 and 5");
    }

    public static void insert(Review review) {
        validate(review);
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            em.persist(review);
            trans.commit();
        } catch (RuntimeException e) {
            if (trans.isActive()) trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public static void update(Review review) {
        validate(review);
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            Review current = em.find(Review.class, review.getReviewId());
            if (current == null) throw new IllegalArgumentException("Review not found");
            current.setRating(review.getRating());
            current.setComment(review.getComment());
            trans.commit();
        } catch (RuntimeException e) {
            if (trans.isActive()) trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public static boolean delete(String reviewId) {
        if (reviewId == null) return false;
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            Review review = em.find(Review.class, reviewId);
            if (review == null) {
                trans.rollback();
                return false;
            }
            em.remove(review);
            trans.commit();
            return true;
        } catch (RuntimeException e) {
            if (trans.isActive()) trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public static Review findById(String reviewId) {
        if (reviewId == null) return null;
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            return em.find(Review.class, reviewId);
        }
    }

    public static List<Review> findAll() {
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            return em.createQuery("SELECT r FROM Review r ORDER BY r.reviewId", Review.class).getResultList();
        }
    }

    public static List<Review> findByProductId(String productId) {
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            return em.createQuery("SELECT r FROM Review r WHERE r.product.productId = :id ORDER BY r.reviewId", Review.class)
                    .setParameter("id", productId).getResultList();
        }
    }

    public static List<Review> findByUserId(String userId) {
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            return em.createQuery("SELECT r FROM Review r WHERE r.user.userId = :id ORDER BY r.reviewId", Review.class)
                    .setParameter("id", userId).getResultList();
        }
    }

    public static double getAverageRating(String productId) {
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            Double average = em.createQuery("SELECT AVG(r.rating) FROM Review r WHERE r.product.productId = :id", Double.class)
                    .setParameter("id", productId).getSingleResult();
            return average == null ? 0.0 : average;
        }
    }

    public static long countByProductId(String productId) {
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            return em.createQuery("SELECT COUNT(r) FROM Review r WHERE r.product.productId = :id", Long.class)
                    .setParameter("id", productId).getSingleResult();
        }
    }
}
