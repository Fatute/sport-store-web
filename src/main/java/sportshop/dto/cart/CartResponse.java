package sportshop.dto.cart;

import java.math.BigDecimal;
import java.util.List;

public record CartResponse(
        String cartId,
        List<CartItemResponse> items,
        int totalUnits,
        BigDecimal subtotal
) {
}
