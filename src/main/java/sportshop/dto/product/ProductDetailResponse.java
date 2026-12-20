package sportshop.dto.product;

import java.math.BigDecimal;
import java.util.List;

public record ProductDetailResponse(
        String productId,
        String productName,
        String gender,
        BrandResponse brand,
        CategoryResponse category,
        BigDecimal basePrice,
        boolean active,
        List<VariantResponse> variants,
        List<ProductImageResponse> images
) {
}
