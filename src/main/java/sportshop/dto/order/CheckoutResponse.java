package sportshop.dto.order;

import java.math.BigDecimal;
import java.util.Map;

public record CheckoutResponse(String orderId,
                               Map<String, Double> unitPrices,
                               BigDecimal subtotal,
                               BigDecimal shipping,
                               BigDecimal discount,
                               BigDecimal total) {
}
