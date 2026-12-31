package sportshop.service.order;

import sportshop.service.admin.InventoryService;
import sportshop.dao.customer.AddressDAO;
import sportshop.dao.order.OrderDAO;
import sportshop.dao.order.OrderItemDAO;
import sportshop.dao.order.PaymentDAO;
import sportshop.dao.product.ProductVariantDAO;
import sportshop.dto.order.OrderDetailResponse;
import sportshop.dto.order.OrderItemResponse;
import sportshop.dto.order.OrderSummaryResponse;
import sportshop.dto.order.PaymentResponse;
import sportshop.model.admin.InventoryLog;
import sportshop.model.customer.Address;
import sportshop.model.order.Order;
import sportshop.model.order.OrderItem;
import sportshop.model.order.Payment;
import sportshop.model.product.ProductVariant;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.ArrayList;
import java.util.Locale;

public class OrderService {

    private final InventoryService inventoryService;

    public OrderService(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    private void validateCustomer(String customerId) {
        if (customerId == null || customerId.isBlank()) {
            throw new IllegalArgumentException("Thiếu mã khách hàng");
        }
    }

    private Order getCustomerOrder(String customerId, String orderId) {
        validateCustomer(customerId);
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("Thiếu mã đơn hàng");
        }
        Order order = OrderDAO.findById(orderId);
        if (order == null || order.getCustomer() == null || !customerId.equals(order.getCustomer().getUserId())) {
            throw new IllegalArgumentException("Không tìm thấy đơn hàng");
        }
        return order;
    }

    OrderSummaryResponse toSummaryResponse(Order order) {
        int totalUnits = 0;
        for (OrderItem item : OrderItemDAO.findByOrderId(order.getOrderId())) {
            totalUnits += item.getQuantity();
        }
        Payment payment = PaymentDAO.findByOrderId(order.getOrderId());
        return new OrderSummaryResponse(order.getOrderId(), order.getCreatedAt(), order.getStatus(),
                totalUnits, order.getTotalAmount(), payment == null ? null : payment.getPaymentStatus());
    }

    OrderDetailResponse toDetailResponse(Order order) {
        Address address = AddressDAO.findById(order.getAddressId());
        if (address != null && !order.getCustomer().getUserId().equals(address.getCustomerId())) {
            address = null;
        }

        List<OrderItemResponse> items = new ArrayList<>();
        for (OrderItem item : OrderItemDAO.findByOrderId(order.getOrderId())) {
            ProductVariant variant = ProductVariantDAO.findById(item.getVariantId());
            String name = variant == null || variant.getProduct() == null
                    ? null : variant.getProduct().getProductName();
            BigDecimal price = BigDecimal.valueOf(item.getUnitPrice());
            items.add(new OrderItemResponse(item.getVariantId(), name,
                    variant == null ? null : variant.getSize(), variant == null ? null : variant.getColor(),
                    item.getQuantity(), price, price.multiply(BigDecimal.valueOf(item.getQuantity()))));
        }

        Payment payment = PaymentDAO.findByOrderId(order.getOrderId());
        PaymentResponse paymentInfo = payment == null ? null : new PaymentResponse(
                payment.getPaymentId(), order.getOrderId(), payment.getPaymentMethod(),
                payment.getPaymentStatus(), payment.getPaidAt());
        return new OrderDetailResponse(order.getOrderId(), order.getCreatedAt(), order.getStatus(),
                address == null ? null : address.getRecipientName(), address == null ? null : address.getPhone(),
                address == null ? null : address.getStreetAddress() + ", " + address.getCity(),
                items, order.getTotalAmount(), paymentInfo);
    }


    OrderDetailResponse cancelAndRestoreStock(Order order, Payment payment) {
        if (!"PENDING".equals(order.getStatus())) {
            throw new IllegalStateException("Chỉ được hủy đơn đang chờ xác nhận");
        }
        String orderId = order.getOrderId();
        if (payment == null || !"UNPAID".equals(payment.getPaymentStatus())) {
            throw new IllegalStateException("Chỉ có thể hủy đơn chưa thanh toán.");
        }

        List<OrderItem> items = OrderItemDAO.findByOrderId(orderId);
        List<InventoryLog> refunds = inventoryService.buildOrderLogs(orderId, items, true);
        if (refunds.isEmpty()) throw new IllegalStateException("Đơn hàng không có sản phẩm để hoàn kho");

        if (!OrderDAO.cancelOrder(orderId, refunds)) {
            throw new IllegalStateException("Trạng thái đơn hàng đã thay đổi");
        }
        return toDetailResponse(OrderDAO.findById(orderId));
    }

    public List<OrderSummaryResponse> listOrders(String customerId, String keyword, String status, String month) {
        validateCustomer(customerId);
        return filterOrders(OrderDAO.findByCustomerId(customerId), keyword, status, month);
    }

    List<OrderSummaryResponse> filterOrders(List<Order> orders, String keyword, String status, String month) {
        String key = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        YearMonth period = month == null || month.isBlank() ? null : YearMonth.parse(month);
        List<OrderSummaryResponse> result = new ArrayList<>();
        for (Order order : orders) {
            if (!order.getOrderId().toLowerCase(Locale.ROOT).contains(key)) continue;
            if (status != null && !status.isBlank() && !status.equals(order.getStatus())) continue;
            if (period != null && !period.equals(YearMonth.from(order.getCreatedAt()))) continue;
            result.add(toSummaryResponse(order));
        }
        return result;
    }

    public OrderDetailResponse getOrderDetail(String customerId, String orderId) {
        return toDetailResponse(getCustomerOrder(customerId, orderId));
    }

    public OrderDetailResponse cancel(String customerId, String orderId, boolean confirmUnpaid) {
        Order order = getCustomerOrder(customerId, orderId);
        Payment payment = PaymentDAO.findByOrderId(order.getOrderId());
        if (payment != null && VietQr.METHOD.equals(payment.getPaymentMethod()) && !confirmUnpaid) {
            throw new IllegalStateException("Vui lòng xác nhận bạn chưa chuyển khoản trước khi hủy đơn.");
        }
        return cancelAndRestoreStock(order, payment);
    }
}
