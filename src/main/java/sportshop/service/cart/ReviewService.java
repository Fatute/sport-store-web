package sportshop.service.cart;

import sportshop.dao.DaoSupport;
import sportshop.dao.product.ReviewDAO;
import sportshop.dto.cart.ReviewCreateRequest;
import sportshop.dto.cart.ReviewPageResponse;
import sportshop.dto.cart.ReviewResponse;
import sportshop.dto.cart.ReviewUpdateRequest;
import sportshop.model.User;
import sportshop.model.product.Product;
import sportshop.model.product.Review;

import java.util.List;
import java.util.UUID;

public class ReviewService {

    public ReviewPageResponse list(String productId) {
        if (productId == null || productId.isBlank()) {
            throw new IllegalArgumentException("Thiếu productId");
        }
        List<Review> reviews = ReviewDAO.findByProductId(productId);
        double avg = ReviewDAO.getAverageRating(productId);
        long count = ReviewDAO.countByProductId(productId);

        List<ReviewResponse> items = reviews.stream()
                .map(r -> new ReviewResponse(
                        r.getReviewId(),
                        r.getProduct().getProductId(),
                        resolveAuthorName(r.getUser().getUserId()), // TODO: lấy tên hiển thị từ User/CustomerDAO
                        r.getRating(),
                        r.getComment()
                ))
                .toList();
        return new ReviewPageResponse(items, avg, count);
    }

    public ReviewResponse add(String userId, ReviewCreateRequest input) {
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("Thiếu userId");
        }
        if (input == null || input.productId() == null || input.productId().isBlank()) {
            throw new IllegalArgumentException("Thiếu productId");
        }
        checkRating(input.rating());

        // Kiểm tra sản phẩm tồn tại
        Product product = DaoSupport.read(em -> em.find(Product.class, input.productId()));
        if (product == null) {
            throw new CartService.NotFoundException("Không tìm thấy sản phẩm: " + input.productId());
        }

        User userRef = DaoSupport.read(em -> em.getReference(User.class, userId));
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
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("Thiếu userId");
        }
        if (input == null || input.reviewId() == null || input.reviewId().isBlank()) {
            throw new IllegalArgumentException("Thiếu reviewId");
        }
        checkRating(input.rating());

        Review review = ReviewDAO.findById(input.reviewId());
        if (review == null) {
            throw new CartService.NotFoundException("Không tìm thấy đánh giá");
        }
        if (!userId.equals(review.getUser().getUserId())) {
            throw new SecurityException("Không có quyền sửa đánh giá của người khác");
        }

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
        if (userId == null || userId.isBlank() || reviewId == null || reviewId.isBlank()) {
            throw new IllegalArgumentException("Thiếu thông tin xóa đánh giá");
        }
        Review review = ReviewDAO.findById(reviewId);
        if (review == null) {
            throw new CartService.NotFoundException("Không tìm thấy đánh giá");
        }
        if (!userId.equals(review.getUser().getUserId())) {
            throw new SecurityException("Không có quyền xóa đánh giá của người khác");
        }
        // TODO: gọi ReviewDAO.delete(reviewId) khi bạn bổ sung hàm delete
    }

    private void checkRating(int rating) {
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating phải từ 1 đến 5");
        }
    }

    private String resolveAuthorName(String userId) {
        // TODO: truy vấn tên hiển thị từ User/CustomerDAO theo userId
        return userId;
    }
}