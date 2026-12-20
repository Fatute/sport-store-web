package sportshop.service.order;

import sportshop.dao.admin.AdminDAO;
import sportshop.dao.order.OrderDAO;
import sportshop.dto.order.OrderDetailResponse;
import sportshop.dto.order.OrderStatusRequest;
import sportshop.dto.order.OrderSummaryResponse;
import sportshop.model.order.Order;

import java.util.ArrayList;
import java.util.List;

public class AdminOrderService {

    private final AdminDAO adminDAO = new AdminDAO();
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

    private void validateStatusChange(Order order, OrderStatusRequest request) {
        String currentStatus = order.getStatus();
        String newStatus = request.status();
        if (newStatus == null || newStatus.isBlank()) {
            throw new IllegalArgumentException("Thiếu trạng thái đơn hàng");
        }
        if (currentStatus == null || newStatus.equals(currentStatus)) {
            throw new IllegalStateException("Trạng thái đơn hàng không hợp lệ");
        }
        if (request.confirmCod() && !"COMPLETED".equals(newStatus)) {
            throw new IllegalArgumentException("Chỉ xác nhận thu tiền COD khi hoàn tất đơn hàng");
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
        List<Order> orders = status == null || status.isBlank()
                ? OrderDAO.findAll() : OrderDAO.findByStatus(status.trim());
        List<OrderSummaryResponse> result = new ArrayList<>();
        for (Order order : orders) {
            result.add(orderService.toSummaryResponse(order));
        }
        return result;
    }

    public OrderDetailResponse detail(String orderId) {
        return orderService.toDetailResponse(getOrder(orderId));
    }

    public OrderDetailResponse changeStatus(String adminId, OrderStatusRequest request) {
        if (adminId == null || adminId.isBlank() || adminDAO.findById(adminId) == null) {
            throw new SecurityException("Không có quyền cập nhật đơn hàng");
        }
        if (request == null) {
            throw new IllegalArgumentException("Thiếu yêu cầu cập nhật đơn hàng");
        }
        Order order = getOrder(request.orderId());
        validateStatusChange(order, request);

        if ("CANCELLED".equals(request.status())) {
            return orderService.cancelAndRestoreStock(order);
        }
        if ("COMPLETED".equals(request.status())) {
            paymentService.confirmPaid(order.getOrderId());
        } else if (!OrderDAO.updateStatus(order.getOrderId(), request.status())) {
            throw new IllegalStateException("Trạng thái đơn hàng đã thay đổi");
        }
        return detail(order.getOrderId());
    }
}
