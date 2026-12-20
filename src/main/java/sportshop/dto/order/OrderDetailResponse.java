package sportshop.dto.order;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderDetailResponse(String orderId,
                                  LocalDateTime createAt,
                                  String status,
                                  String recipientName,
                                  String recipientPhone,
                                  String fullAddress,
                                  List<OrderItemResponse> items,
                                  BigDecimal total,
                                  PaymentResponse payment) {
}
