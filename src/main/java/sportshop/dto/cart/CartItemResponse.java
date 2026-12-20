package sportshop.dto.cart;

import java.math.BigDecimal;

public record CartItemResponse(
        String variantId,
        String productId,
        String name,
        String size,
        String color,
        String imageUrl,
        BigDecimal unitPrice,
        int quantity,
        BigDecimal lineTotal,
        long stock
) {
}
