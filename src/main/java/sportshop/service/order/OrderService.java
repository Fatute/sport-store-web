package sportshop.service.order;

import sportshop.dao.admin.InventoryLogDAO;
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
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class OrderService {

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

    private int outstandingQuantity(String orderId, String variantId) {
        int remaining = 0;
        for (InventoryLog log : InventoryLogDAO.findByVariantId(variantId)) {
            String note = log.getNote();
            // CheckoutService ghi mã đơn trực tiếp, InventoryService thêm tiền tố ORDER:.
            boolean exported = "EXPORT".equals(log.getActionType())
                    && (orderId.equals(note) || ("ORDER:" + orderId).equals(note));
            boolean restored = "IMPORT".equals(log.getActionType()) && ("CANCEL_ORDER:" + orderId).equals(note);
            if (exported || restored) remaining = Math.subtractExact(remaining, log.getQuantityChange());
        }
        return remaining;
    }

    OrderDetailResponse cancelAndRestoreStock(Order order) {
        if (!"PENDING".equals(order.getStatus())) {
            throw new IllegalStateException("Chỉ được hủy đơn đang chờ xác nhận");
        }
        String orderId = order.getOrderId();
        Payment payment = PaymentDAO.findByOrderId(orderId);
        if (payment != null && "PAID".equals(payment.getPaymentStatus())) {
            throw new IllegalStateException("Không thể hủy đơn đã thanh toán");
        }

        List<InventoryLog> refunds = new ArrayList<>();
        Set<String> variants = new HashSet<>();
        for (OrderItem item : OrderItemDAO.findByOrderId(orderId)) {
            String variantId = item.getVariantId();
            if (!variants.add(variantId)) continue;
            int quantity = outstandingQuantity(orderId, variantId);
            if (quantity > 0) {
                refunds.add(new InventoryLog(UUID.randomUUID().toString(), variantId,
                        "IMPORT", quantity, "CANCEL_ORDER:" + orderId));
            }
        }

        if (!OrderDAO.cancelOrder(orderId, refunds)) {
            throw new IllegalStateException("Trạng thái đơn hàng đã thay đổi");
        }
        return toDetailResponse(OrderDAO.findById(orderId));
    }

    public List<OrderSummaryResponse> listOrders(String customerId) {
        validateCustomer(customerId);
        List<OrderSummaryResponse> result = new ArrayList<>();
        for (Order order : OrderDAO.findByCustomerId(customerId)) {
            result.add(toSummaryResponse(order));
        }
        return result;
    }

    public OrderDetailResponse getOrderDetail(String customerId, String orderId) {
        return toDetailResponse(getCustomerOrder(customerId, orderId));
    }

    public OrderDetailResponse cancel(String customerId, String orderId) {
        return cancelAndRestoreStock(getCustomerOrder(customerId, orderId));
    }
}
