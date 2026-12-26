package sportshop.dto.cart;

public record ReviewResponse(String reviewId, String productId,String userId, String authorName, int rating, String comment) {}
