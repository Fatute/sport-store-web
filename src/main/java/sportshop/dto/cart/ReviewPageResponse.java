package sportshop.dto.cart;

import java.util.List;

public record ReviewPageResponse(List<ReviewResponse> items, double averageRating, long count) {
}
