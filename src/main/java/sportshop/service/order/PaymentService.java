package sportshop.service.order;

import jakarta.persistence.EntityManager;
import sportshop.dao.order.OrderDAO;
import sportshop.dao.order.PaymentDAO;
import sportshop.model.order.Order;
import sportshop.model.order.Payment;

import java.time.LocalDateTime;
import java.util.UUID;

public class PaymentService {

    // Khung TV04 cho giao dịch chung. Giữ các hàm độc lập đang dùng bên dưới.
    public Payment createCod(EntityManager em, Order order) {
        // TODO: Kiểm tra PENDING và tạo một thanh toán UNPAID trong giao dịch của checkout.
        throw new UnsupportedOperationException("Chưa triển khai tạo COD trong giao dịch chung");
    }

    public Payment confirmPaid(EntityManager em, String orderId, LocalDateTime paidAt) {
        // TODO: Khóa đơn, ghi lần thu COD đầu tiên và hoàn tất đơn trong cùng giao dịch.
        throw new UnsupportedOperationException("Chưa triển khai xác nhận COD trong giao dịch chung");
    }

    private void validateOrderId(String orderId) {
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("Thiếu mã đơn hàng");
        }
    }

    private Order getPendingOrder(String orderId) {
        validateOrderId(orderId);

        Order order = OrderDAO.findById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("Không tìm thấy đơn hàng");
        }

        if (!"PENDING".equals(order.getStatus())) {
            throw new IllegalStateException("Chỉ tạo thanh toán COD cho đơn đang chờ xác nhận");
        }

        return order;
    }

    // CheckoutService gọi sau khi lưu đơn hàng.
    public Payment createCod(Order order) {
        if (order == null) {
            throw new IllegalArgumentException("Thiếu đơn hàng");
        }

        Order savedOrder = getPendingOrder(order.getOrderId());

        if (PaymentDAO.findByOrderId(savedOrder.getOrderId()) != null) {
            throw new IllegalStateException("Đơn hàng đã có thanh toán");
        }

        Payment payment = new Payment(
                UUID.randomUUID().toString(),
                savedOrder.getOrderId(),
                "COD",
                null,
                "UNPAID",
                null
        );

        payment.setOrder(savedOrder);
        PaymentDAO.insert(payment);

        return payment;
    }

    // Chỉ gọi sau khi quản trị viên xác nhận đã thu tiền COD.
    public Payment confirmPaid(String orderId) {
        validateOrderId(orderId);
        return PaymentDAO.confirmCodAndCompleteOrder(orderId);
    }
}
