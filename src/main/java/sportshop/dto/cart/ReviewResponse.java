package sportshop.dto.cart;

public record ReviewResponse(
        String reviewId,
        String productId,
        String authorName,
        int rating,
        String comment
) {
}
