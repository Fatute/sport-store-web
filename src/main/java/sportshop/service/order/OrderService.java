package sportshop.service.order;

import sportshop.dto.order.OrderDetailResponse;
import sportshop.dto.order.OrderSummaryResponse;
import sportshop.model.order.Order;

import java.util.List;

public class OrderService {

    private Order getCustomerOrder(String customerId, String orderId) {
        // TODO: Truy vấn DAO theo cả customerId và orderId để kiểm tra quyền sở hữu.
        throw new UnsupportedOperationException("Chưa triển khai lấy đơn hàng của khách");
    }

    // Dùng chung với AdminOrderService sau khi kiểm tra quyền truy cập.
    OrderSummaryResponse toSummaryResponse(Order order) {
        // TODO: Tổng hợp số lượng sản phẩm, tổng tiền và trạng thái thanh toán.
        throw new UnsupportedOperationException("Chưa triển khai tóm tắt đơn hàng");
    }

    OrderDetailResponse toDetailResponse(Order order) {
        // TODO: Ghép thông tin giao hàng, các dòng sản phẩm và thanh toán.
        throw new UnsupportedOperationException("Chưa triển khai chuyển đổi chi tiết đơn hàng");
    }

    OrderDetailResponse cancelAndRestoreStock(Order order) {
        // TODO: Hủy và hoàn kho trong cùng giao dịch, chỉ hoàn một lần nếu đã xuất.
        throw new UnsupportedOperationException("Chưa triển khai hủy đơn và hoàn kho");
    }

    public List<OrderSummaryResponse> listOrders(String customerId) {
        // TODO: Gọi OrderDAO.findByCustomerId và chuyển từng đơn thành OrderSummaryResponse.
        throw new UnsupportedOperationException("Chưa triển khai lịch sử đơn hàng");
    }

    public OrderDetailResponse getOrderDetail(String customerId, String orderId) {
        // TODO: Gọi getCustomerOrder rồi chuyển kết quả bằng toDetailResponse.
        throw new UnsupportedOperationException("Chưa triển khai xem chi tiết đơn hàng");
    }

    public OrderDetailResponse cancel(String customerId, String orderId) {
        // TODO: Kiểm tra chủ đơn và trạng thái PENDING trước khi gọi cancelAndRestoreStock.
        throw new UnsupportedOperationException("Chưa triển khai khách hàng hủy đơn");
    }
}
