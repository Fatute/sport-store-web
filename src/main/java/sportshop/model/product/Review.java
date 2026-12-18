package sportshop.model.product;

import java.io.Serializable;
import jakarta.persistence.*;
import sportshop.model.User;

@Entity
@Table(name = "reviews")
public class Review implements Serializable {
    @Id
    @Column(name = "review_id", nullable = false)
    private String reviewId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_reviews_user"))
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_reviews_product"))
    private Product product;

    @Column(name = "rating",nullable = false)
    private int rating;

    @Column(name = "comment",columnDefinition = "TEXT")
    private String comment;

    public Review() {
        this.reviewId = "";
        this.rating = 0;
        this.comment = "";
    }

    public Review(String reviewId, User user, Product product, int rating, String comment) {
        this.reviewId = reviewId;
        this.user = user;
        this.product = product;
        this.rating = rating;
        this.comment = comment;
    }

    public String getReviewId() {
        return reviewId;
    }

    public void setReviewId(String reviewId) {
        this.reviewId = reviewId;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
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
