package sportshop.service.order;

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
        // TODO: Kiểm tra mã đơn và lấy đơn kèm sản phẩm qua OrderDAO.findWithItems.
        throw new UnsupportedOperationException("Chưa triển khai tìm đơn hàng");
    }

    private void validateStatusChange(Order order, OrderStatusRequest request) {
        // TODO: Kiểm tra bước chuyển, chặn thay đổi đơn COMPLETED hoặc CANCELLED.
        // TODO: Yêu cầu confirmCod khi hoàn tất đơn COD.
        throw new UnsupportedOperationException("Chưa triển khai kiểm tra chuyển trạng thái");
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
