package sportshop.dto.order;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OrderSummaryResponse(String orderId,
                                   LocalDateTime createAt,
                                   String status,
                                   int totalUnits,
                                   BigDecimal total,
                                   String paymentStatus) {
}
