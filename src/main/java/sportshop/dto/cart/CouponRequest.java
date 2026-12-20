package sportshop.dto.cart;

import java.util.List;

public record CouponRequest(String couponCode, List<String> selectedVariantIds) {
}
