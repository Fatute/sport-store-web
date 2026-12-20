package sportshop.dto.cart;

public record ReviewCreateRequest(String productId, int rating, String comment) {
}
