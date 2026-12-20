package sportshop.dto.product;

import java.math.BigDecimal;

public record ProductQuery(
        String keyword,
        String category,
        String brand,
        BigDecimal minPrice,
        BigDecimal maxPrice,
        String sort,
        int page,
        int size
) {
}
