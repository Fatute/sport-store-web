package sportshop.model.product;

import java.io.Serializable;
import jakarta.persistence.*;

@Entity
@Table(name = "reviews")
public class Review implements Serializable {
    @Id
    @Column(name = "review_id", nullable = false)
    private String reviewId;

    @Column(name = "user_id", nullable = false)
    private String userId;

    @Column(name = "product_id", nullable = false)
    private String productId;

    @Column(name = "rating",nullable = false)
    private int rating;

    @Column(name = "comment",columnDefinition = "TEXT")
    private String comment;

    public Review() {
        this.reviewId = "";
        this.userId = "";
        this.productId = "";
        this.rating = 0;
        this.comment = "";
    }

    public Review(String reviewId, String userId, String productId, int rating, String comment) {
        this.reviewId = reviewId;
        this.userId = userId;
        this.productId = productId;
        this.rating = rating;
        this.comment = comment;
    }

    public String getReviewId() {
        return reviewId;
    }

    public void setReviewId(String reviewId) {
        this.reviewId = reviewId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}
