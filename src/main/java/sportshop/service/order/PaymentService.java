package sportshop.service.order;

import sportshop.dao.order.OrderDAO;
import sportshop.dao.order.PaymentDAO;
import sportshop.model.order.Order;
import sportshop.model.order.Payment;

import java.util.UUID;

public class PaymentService {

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

    public Payment createCod(Order order) {
        if (order == null) {
            throw new IllegalArgumentException("Thiếu đơn hàng");
        }

        Order savedOrder = getPendingOrder(order.getOrderId());

        if (PaymentDAO.findByOrderId(savedOrder.getOrderId()) != null) {
            throw new IllegalStateException("Đơn hàng đã có thanh toán");
        }

        Payment payment = buildPayment(savedOrder, "COD");
        PaymentDAO.insert(payment);
        return payment;
    }

    Payment buildPayment(Order savedOrder, String method) {
        Payment payment = new Payment(
                UUID.randomUUID().toString(),
                savedOrder.getOrderId(),
                method,
                null,
                "UNPAID",
                null
        );

        payment.setOrder(savedOrder);

        return payment;
    }

    // Chỉ gọi sau khi quản trị viên xác nhận đã thu tiền COD.
    public Payment confirmPaid(String orderId) {
        validateOrderId(orderId);
        Order order = OrderDAO.findById(orderId);
        if (order == null) throw new IllegalArgumentException("Không tìm thấy đơn hàng");
        String status = order.getStatus();
        if (!"SHIPPING".equals(status) && !"COMPLETED".equals(status)) {
            throw new IllegalStateException("Đơn hàng chưa ở trạng thái được xác nhận thu tiền");
        }
        return PaymentDAO.confirmCodAndCompleteOrder(orderId, status);
    }
}
