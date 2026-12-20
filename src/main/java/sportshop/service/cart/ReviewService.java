package sportshop.service.cart;

import jakarta.persistence.EntityManager;
import sportshop.dao.product.ReviewDAO;
import sportshop.dto.cart.ReviewCreateRequest;
import sportshop.dto.cart.ReviewPageResponse;
import sportshop.dto.cart.ReviewResponse;
import sportshop.dto.cart.ReviewUpdateRequest;
import sportshop.model.User;
import sportshop.model.product.Product;
import sportshop.model.product.Review;
import sportshop.util.DBUtil;

import java.util.List;
import java.util.UUID;

public class ReviewService {

    private void requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
    }

    private void checkRating(int rating) {
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating phải nằm trong khoảng từ 1 đến 5");
        }
    }

    private Review getOwnedReview(String userId, String reviewId) {
        requireText(userId, "Thiếu userId");
        requireText(reviewId, "Thiếu reviewId");

        Review review = ReviewDAO.findById(reviewId);
        if (review == null) {
            throw new CartService.NotFoundException("Không tìm thấy đánh giá");
        }
        if (!userId.equals(review.getUser().getUserId())) {
            throw new SecurityException("Không có quyền thao tác đánh giá của người khác");
        }
        return review;
    }

    public ReviewPageResponse list(String productId) {
        requireText(productId, "Thiếu productId");

        List<Review> reviews = ReviewDAO.findByProductId(productId);
        double avg = ReviewDAO.getAverageRating(productId);
        long count = ReviewDAO.countByProductId(productId);

        List<ReviewResponse> items = reviews.stream()
                .map(r -> new ReviewResponse(
                        r.getReviewId(),
                        r.getProduct().getProductId(),
                        resolveAuthorName(r.getUser().getUserId()),
                        r.getRating(),
                        r.getComment()
                ))
                .toList();
        return new ReviewPageResponse(items, avg, count);
    }

    public ReviewResponse add(String userId, ReviewCreateRequest input) {
        requireText(userId, "Thiếu userId");
        if (input == null) {
            throw new IllegalArgumentException("Thiếu dữ liệu đánh giá");
        }
        requireText(input.productId(), "Thiếu productId");
        checkRating(input.rating());

        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        Product product;
        User userRef;
        try {
            product = em.find(Product.class, input.productId());
            if (product == null) {
                throw new CartService.NotFoundException("Không tìm thấy sản phẩm: " + input.productId());
            }
            userRef = em.getReference(User.class, userId);
        } finally {
            em.close();
        }

        Review review = new Review(
                UUID.randomUUID().toString(),
                userRef,
                product,
                input.rating(),
                input.comment()
        );
        ReviewDAO.insert(review);

        return new ReviewResponse(
                review.getReviewId(),
                product.getProductId(),
                resolveAuthorName(userId),
                review.getRating(),
                review.getComment()
        );
    }

    public ReviewResponse update(String userId, ReviewUpdateRequest input) {
        if (input == null) {
            throw new IllegalArgumentException("Thiếu dữ liệu cập nhật");
        }
        checkRating(input.rating());

        Review review = getOwnedReview(userId, input.reviewId());
        review.setRating(input.rating());
        review.setComment(input.comment());
        ReviewDAO.update(review);

        return new ReviewResponse(
                review.getReviewId(),
                review.getProduct().getProductId(),
                resolveAuthorName(userId),
                review.getRating(),
                review.getComment()
        );
    }

    public void delete(String userId, String reviewId) {
        getOwnedReview(userId, reviewId);
        // TODO: gọi ReviewDAO.delete(reviewId) khi bạn bổ sung hàm delete
    }

    private String resolveAuthorName(String userId) {
        // TODO: lấy tên hiển thị từ User/CustomerDAO theo userId
        return userId;
    }
}
