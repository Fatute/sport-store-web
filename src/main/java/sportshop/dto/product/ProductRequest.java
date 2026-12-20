package sportshop.dto.product;

import java.math.BigDecimal;
import java.util.List;

public record ProductRequest(
        String productName,
        String gender,
        BigDecimal basePrice,
        String categoryId,
        String brandId,
        List<VariantRequest> variants,
        List<ProductImageRequest> images
) {
}
