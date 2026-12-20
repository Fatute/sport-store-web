package sportshop.dto.product;

import java.math.BigDecimal;

public record VariantResponse(
        String variantId,
        String productId,
        String sku,
        String size,
        String color,
        BigDecimal price,
        boolean active,
        long stock,
        String imageUrl
) {
}
