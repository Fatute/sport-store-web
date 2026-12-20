package sportshop.dto.cart;

public record ReviewUpdateRequest(String reviewId, int rating, String comment) {
}
