package sportshop.dto.product;

import java.math.BigDecimal;

public record VariantRequest(
        String variantId,
        String sku,
        String size,
        String color,
        BigDecimal price
) {
}
