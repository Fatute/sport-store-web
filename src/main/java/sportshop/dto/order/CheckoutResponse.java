package sportshop.dto.order;

import java.math.BigDecimal;

public record CheckoutReponse(String orderId,
                              BigDecimal subTotal,
                              BigDecimal shipping,
                              BigDecimal discount,
                              BigDecimal total) {
}
