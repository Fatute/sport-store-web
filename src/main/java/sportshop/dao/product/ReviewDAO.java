package sportshop.dao.product;

import sportshop.model.product.Review;
import java.util.List;
import static sportshop.dao.DaoSupport.*;

public class ReviewDAO {
    private static void validate(Review review) {
        if (review == null) throw new IllegalArgumentException("Review must not be null");
        if (review.getRating() < 1 || review.getRating() > 5)
            throw new IllegalArgumentException("Rating must be between 1 and 5");
    }

    public static void insert(Review review) {
        validate(review);
        write(em -> { em.persist(review); return null; });
    }

    public static void update(Review review) {
        validate(review);
        write(em -> {
            Review current = em.find(Review.class, review.getReviewId());
            if (current == null) throw new IllegalArgumentException("Review not found");
            current.setRating(review.getRating());
            current.setComment(review.getComment());
            return null;
        });
    }

    public static boolean delete(String reviewId) {
        if (reviewId == null) return false;
        return write(em -> {
            Review review = em.find(Review.class, reviewId);
            if (review == null) return false;
            em.remove(review);
            return true;
        });
    }

    public static Review findById(String reviewId) {
        return reviewId == null ? null : read(em -> em.find(Review.class, reviewId));
    }

    public static List<Review> findAll() {
        return read(em -> em.createQuery("SELECT r FROM Review r ORDER BY r.reviewId", Review.class).getResultList());
    }

    public static List<Review> findByProductId(String productId) {
        return read(em -> em.createQuery("SELECT r FROM Review r WHERE r.product.productId = :id ORDER BY r.reviewId", Review.class)
                .setParameter("id", productId).getResultList());
    }

    public static List<Review> findByUserId(String userId) {
        return read(em -> em.createQuery("SELECT r FROM Review r WHERE r.user.userId = :id ORDER BY r.reviewId", Review.class)
                .setParameter("id", userId).getResultList());
    }

    public static double getAverageRating(String productId) {
        Double average = read(em -> em.createQuery("SELECT AVG(r.rating) FROM Review r WHERE r.product.productId = :id", Double.class)
                .setParameter("id", productId).getSingleResult());
        return average == null ? 0.0 : average;
    }

    public static long countByProductId(String productId) {
        return read(em -> em.createQuery("SELECT COUNT(r) FROM Review r WHERE r.product.productId = :id", Long.class)
                .setParameter("id", productId).getSingleResult());
    }
}
