package sportshop.service.order;

import sportshop.dao.admin.AdminDAO;
import sportshop.dao.order.OrderDAO;
import sportshop.dao.order.PaymentDAO;
import sportshop.dto.order.OrderDetailResponse;
import sportshop.dto.order.OrderStatusRequest;
import sportshop.dto.order.OrderSummaryResponse;
import sportshop.model.order.Order;

import java.util.List;

public class AdminOrderService {

    private final OrderService orderService;
    private final PaymentService paymentService;

    public AdminOrderService(OrderService orderService, PaymentService paymentService) {
        this.orderService = orderService;
        this.paymentService = paymentService;
    }

    private Order getOrder(String orderId) {
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("Thiếu mã đơn hàng");
        }
        Order order = OrderDAO.findById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("Không tìm thấy đơn hàng");
        }
        return order;
    }

    private void validateStatusChange(Order order, OrderStatusRequest request, boolean qr) {
        String currentStatus = order.getStatus();
        String newStatus = request.status();
        if (newStatus == null || newStatus.isBlank()) {
            throw new IllegalArgumentException("Thiếu trạng thái đơn hàng");
        }
        if (currentStatus == null || newStatus.equals(currentStatus)) {
            throw new IllegalStateException("Trạng thái đơn hàng không hợp lệ");
        }
        if (request.confirmCod() && (qr || !"COMPLETED".equals(newStatus))) {
            throw new IllegalArgumentException("Chỉ xác nhận thu tiền COD khi hoàn tất đơn hàng");
        }

        boolean allowed = switch (currentStatus) {
            case "PENDING" -> "CONFIRMED".equals(newStatus) || "CANCELLED".equals(newStatus);
            case "CONFIRMED" -> "SHIPPING".equals(newStatus);
            case "SHIPPING" -> "COMPLETED".equals(newStatus);
            default -> false;
        };
        if (!allowed) {
            throw new IllegalStateException("Không thể chuyển từ " + currentStatus + " sang " + newStatus);
        }

        if (request.confirmTransfer() && (!qr || !"CONFIRMED".equals(newStatus))) {
            throw new IllegalStateException("Chỉ xác nhận chuyển khoản khi xác nhận đơn VietQR.");
        }
        if (qr && "CONFIRMED".equals(newStatus) && !request.confirmTransfer()) {
            throw new IllegalStateException("Hãy đối chiếu giao dịch và xác nhận đã nhận đủ tiền.");
        }
        if (!qr && "COMPLETED".equals(newStatus) && !request.confirmCod()) {
            throw new IllegalStateException(
                    "Vui lòng xác nhận đã thu tiền COD"
            );
        }
    }

    public List<OrderSummaryResponse> list(String keyword, String status, String month) {
        return orderService.filterOrders(OrderDAO.findAll(), keyword, status, month);
    }

    public OrderDetailResponse detail(String orderId) {
        return orderService.toDetailResponse(getOrder(orderId));
    }

    public OrderDetailResponse changeStatus(String adminId, OrderStatusRequest request) {
        if (adminId == null || adminId.isBlank() || AdminDAO.findById(adminId) == null) {
            throw new SecurityException("Không có quyền cập nhật đơn hàng");
        }
        if (request == null) {
            throw new IllegalArgumentException("Thiếu yêu cầu cập nhật đơn hàng");
        }
        Order order = getOrder(request.orderId());
        var payment = PaymentDAO.findByOrderId(order.getOrderId());
        if (payment == null) {
            throw new IllegalStateException("Không tìm thấy thông tin thanh toán của đơn hàng.");
        }
        String method = payment.getPaymentMethod();

        if (!"COD".equals(method) && !VietQr.METHOD.equals(method)) {
            throw new IllegalStateException("Phương thức thanh toán không hợp lệ.");
        }
        boolean qr = VietQr.METHOD.equals(method);
        validateStatusChange(order, request, qr);

        if ("CANCELLED".equals(request.status())) {
            return orderService.cancelAndRestoreStock(order, payment);
        }
        if (qr && "CONFIRMED".equals(request.status())) {
            PaymentDAO.confirmTransferAndOrder(order.getOrderId());
        } else if (qr && !"PAID".equals(payment.getPaymentStatus())) {
            throw new IllegalStateException("Chưa xác nhận chuyển khoản.");
        } else if (!qr && "COMPLETED".equals(request.status())) {
            paymentService.confirmPaid(order.getOrderId());
        } else if (!OrderDAO.updateStatus(order.getOrderId(), order.getStatus(), request.status())) {
            throw new IllegalStateException("Trạng thái đơn hàng đã thay đổi");
        }
        return detail(order.getOrderId());
    }
}
