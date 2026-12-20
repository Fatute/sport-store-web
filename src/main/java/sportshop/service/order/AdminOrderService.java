package sportshop.service.order;

import sportshop.dao.order.OrderDAO;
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
            throw new IllegalArgumentException("Order ID cannot be null");
        }
        Order order = OrderDAO.findById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("Order Not Found");
        }
        return order;
    }

    private void validateStatusChange(Order order, OrderStatusRequest request) {
        if (order == null || request == null) {
            throw new IllegalArgumentException("Order or request object is null");
        }

        if (request.status().isBlank()) {
            throw new IllegalArgumentException("Status or request object is blank");
        }

        String currentStatus = order.getStatus();
        String newStatus = request.status();

        if (currentStatus.equals(newStatus)) {
            throw new  IllegalArgumentException("Status or request object is the same status");
        }

        if ("COMPLETED".equals(currentStatus) || "CANCELLED".equals(currentStatus)) {
            throw new  IllegalArgumentException("Khong duoc chuyen doi trang thai don hang nay");
        }

        switch (currentStatus) {
            case "PENDING":
                if (!"CONFIRMED".equals(newStatus) && !"CANCELLED".equals(newStatus)) {

                    throw new IllegalStateException("Đơn hàng chỉ có thể xác nhận hoặc hủy");
                }
                break;

            case "CONFIRMED":
                if (!"SHIPPING".equals(newStatus)) {
                    throw new IllegalStateException("Đơn hàng chỉ có thể chuyển sang giao hàng");
                }
                break;

            case "SHIPPING":
                if (!"COMPLETED".equals(newStatus)) {
                    throw new IllegalStateException("Đơn hàng chỉ có thể chuyển sang hoàn thành");
                }
                break;

            default:
                throw new IllegalStateException("Trạng thái hiện tại không hợp lệ");
        }

        if ("COMPLETED".equals(newStatus) && !request.confirmCod()) {
            throw new IllegalStateException(
                    "Vui lòng xác nhận đã thu tiền COD"
            );
        }
    }

    public List<OrderSummaryResponse> list(String status) {
        // TODO: Gọi findAll hoặc findByStatus rồi dùng orderService.toSummaryResponse.
        throw new UnsupportedOperationException("Chưa triển khai lọc đơn hàng");
    }

    public OrderDetailResponse detail(String orderId) {
        // TODO: Gọi getOrder rồi dùng orderService.toDetailResponse.
        throw new UnsupportedOperationException("Chưa triển khai xem chi tiết đơn cho quản trị viên");
    }

    public OrderDetailResponse changeStatus(String adminId, OrderStatusRequest request) {
        // TODO: Kiểm tra quản trị viên, dữ liệu yêu cầu và bước chuyển trạng thái.
        // TODO: Khi hủy, dùng orderService.cancelAndRestoreStock.
        // TODO: Khi xác nhận thu COD, gọi paymentService.confirmPaid thay vì updateStatus.
        // TODO: Với các bước còn lại, cập nhật trạng thái và đọc lại chi tiết đơn.
        throw new UnsupportedOperationException("Chưa triển khai cập nhật trạng thái đơn hàng");
    }
}
