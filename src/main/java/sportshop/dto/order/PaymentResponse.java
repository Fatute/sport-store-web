package sportshop.dto.order;

import java.time.LocalDateTime;

public record PaymentReponse(String paymentId,
                             String orderId,
                             String paymentMethod,
                             String paymentStatus,
                             LocalDateTime paidAt) {
}
