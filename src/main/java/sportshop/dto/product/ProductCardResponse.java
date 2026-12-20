package sportshop.dto.product;

import java.math.BigDecimal;

public record ProductCardResponse(
        String productId,
        String productName,
        BigDecimal basePrice,
        String imageUrl
) {
}
