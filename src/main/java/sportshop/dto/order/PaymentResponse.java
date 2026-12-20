package sportshop.dto.order;

import java.time.LocalDateTime;

public record PaymentResponse(String paymentId,
                              String orderId,
                              String paymentMethod,
                              String paymentStatus,
                              LocalDateTime paidAt) {
}
