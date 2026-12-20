package sportshop.dto.cart;

import java.math.BigDecimal;

public record DiscountResponse(String couponId, String code, BigDecimal discount) {
}
