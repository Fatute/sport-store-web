package sportshop.dto.order;

import java.math.BigDecimal;

public record CheckoutResponse(String orderId,
                               BigDecimal subtotal,
                               BigDecimal shipping,
                               BigDecimal discount,
                               BigDecimal total) {
}
