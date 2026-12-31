package sportshop.service.order;

import sportshop.dao.cart.CartDAO;
import sportshop.dao.customer.AddressDAO;
import sportshop.dao.order.OrderDAO;
import sportshop.dao.product.ProductVariantDAO;
import sportshop.dto.order.*;
import sportshop.model.admin.InventoryLog;
import sportshop.model.cart.*;
import sportshop.model.customer.Address;
import sportshop.model.order.*;
import sportshop.model.product.ProductVariant;
import sportshop.service.admin.InventoryService;
import sportshop.service.cart.CouponService;

import java.math.BigDecimal;
import java.util.*;

public class CheckoutService {

    private final CouponService couponService = new CouponService();
    private final PaymentService paymentService;
    private final InventoryService inventoryService;

    public CheckoutService(PaymentService paymentService, InventoryService inventoryService) {
        this.paymentService = paymentService;
        this.inventoryService = inventoryService;
    }

    private void validateRequest(CheckoutRequest request) {

        if (request == null) {
            throw new IllegalArgumentException("Thiếu thông tin đặt hàng");
        }

        if (request.addressId() == null || request.addressId().isBlank()) {
            throw new IllegalArgumentException("Vui lòng chọn địa chỉ giao hàng");
        }

        if (request.selectedVariantIds() == null || request.selectedVariantIds().isEmpty()) {
            throw new IllegalArgumentException("Vui lòng chọn sản phẩm cần mua");
        }

        if (request.note() == null) {
            throw new IllegalArgumentException("Thiếu trường ghi chú");
        }

        if (request.note().length() > 255) {
            throw new IllegalArgumentException("Ghi chú không được vượt quá 255 ký tự.");
        }

        if (!"COD".equalsIgnoreCase(request.paymentMethod())
                && !(VietQr.METHOD.equals(request.paymentMethod()) && VietQr.enabled())) {
            throw new IllegalArgumentException("Phương thức thanh toán chưa khả dụng. Vui lòng chọn COD.");
        }
    }

    private Address getAddress(String customerId, String addressId) {
        Address address = AddressDAO.findById(addressId);

        if (address == null) {
            throw new IllegalArgumentException("Không tìm thấy địa chỉ giao hàng");
        }

        if (customerId == null || !customerId.equals(address.getCustomerId())) {
            throw new IllegalArgumentException("Địa chỉ không thuộc khách hàng");
        }

        return address;
    }

    private List<CartItem> getCartItems(Cart cart, List<String> variantIds) {
        if (cart == null) {
            throw new IllegalArgumentException("Không tìm thấy giỏ hàng");
        }
        if (cart.getCartItems().isEmpty()) {
            throw new IllegalArgumentException("Giỏ hàng trống");
        }

        List<CartItem> selectedCartItems = new ArrayList<>();
        for (CartItem item : cart.getCartItems()) {
            if (variantIds.contains(item.getVariantId())) {
                selectedCartItems.add(item);
            }
        }

        if (selectedCartItems.size() != variantIds.size()) {
            throw new IllegalArgumentException("Sản phẩm đã chọn không khớp với giỏ hàng");
        }

        return selectedCartItems;
    }

    private ProductVariant getProductVariant(String variantId, int quantity) {
        ProductVariant productVariant = ProductVariantDAO.findDetailById(variantId);

        if (productVariant == null) {
            throw new IllegalArgumentException("Không tìm thấy biến thể");
        }

        if (productVariant.getProduct() == null || !productVariant.getProduct().isActive()) {
            throw new IllegalArgumentException("Sản phẩm đã ngừng bán");
        }

        if (!Double.isFinite(productVariant.getPrice()) || productVariant.getPrice() <= 0) {
            throw new IllegalArgumentException("Giá sản phẩm không hợp lệ");
        }

        checkStock(variantId, quantity);

        return productVariant;
    }

    private void checkStock(String variantId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Số lượng sản phẩm không hợp lệ");
        }

        long stock = inventoryService.getStock(variantId);

        if (stock <= 0) {
            throw new IllegalStateException("Sản phẩm đã hết hàng");
        }

        if (stock < quantity) {
            throw new IllegalStateException("Số lượng tồn kho không đủ");
        }
    }

    private Order createOrder(Address address, List<CartItem> items, CheckoutResponse summary,
                              Coupon coupon, String note) {
        Order order = new Order();

        order.setOrderId(UUID.randomUUID().toString());
        order.setCustomer(address.getCustomer());
        order.setAddressId(address.getAddressId());
        order.setCoupon(coupon);
        order.setTotalAmount(summary.total());
        order.setStatus("PENDING");
        order.setNote(note);

        for (CartItem item : items) {
            OrderItem orderItem = new OrderItem(
                    UUID.randomUUID().toString(),
                    item.getVariantId(),
                    item.getQuantity(),
                    summary.unitPrices().get(item.getVariantId())
            );

            order.addOrderItem(orderItem);
        }

        return order;
    }

    public CheckoutResponse preview(String customerId, CheckoutRequest request) {
        return checkout(customerId, request, null);
    }

    public CheckoutResponse placeOrder(String customerId, CheckoutRequest request) {
        return placeOrder(customerId, request, preview(customerId, request));
    }

    public CheckoutResponse placeOrder(String customerId, CheckoutRequest request, CheckoutResponse preview) {
        if (preview == null) {
            throw new IllegalStateException("Vui lòng tính lại trước khi đặt hàng.");
        }
        return checkout(customerId, request, preview);
    }

    private CheckoutResponse checkout(String customerId, CheckoutRequest request, CheckoutResponse preview) {
        validateRequest(request);
        Address address = getAddress(customerId, request.addressId());
        Cart cart = CartDAO.findByCustomerId(customerId);
        List<CartItem> items = getCartItems(cart, request.selectedVariantIds());

        // Luôn tính lại theo giá hiện tại, kể cả khi khách đã xem tổng tiền.
        Map<String, Double> unitPrices = new HashMap<>();
        BigDecimal subtotal = BigDecimal.ZERO;
        for (CartItem item : items) {
            double price = getProductVariant(item.getVariantId(), item.getQuantity()).getPrice();
            unitPrices.put(item.getVariantId(), price);
            BigDecimal lineTotal = BigDecimal.valueOf(price).multiply(BigDecimal.valueOf(item.getQuantity()));
            subtotal = subtotal.add(lineTotal);
        }

        Coupon coupon = couponService.findValidCoupon(request.couponCode(), null);
        BigDecimal discount = couponService.calculateDiscount(coupon, subtotal);
        BigDecimal shipping = subtotal.compareTo(BigDecimal.valueOf(500_000)) >= 0
                ? BigDecimal.ZERO : BigDecimal.valueOf(30_000);
        BigDecimal total = subtotal.add(shipping).subtract(discount);
        boolean qr = VietQr.METHOD.equals(request.paymentMethod());
        if (qr) VietQr.amount(total);

        CheckoutResponse current = new CheckoutResponse(null, Map.copyOf(unitPrices), subtotal, shipping, discount, total);
        if (preview == null) return current;
        if (!current.equals(preview)) {
            throw new IllegalStateException("Giá hoặc ưu đãi đã thay đổi. Vui lòng tính lại.");
        }

        Order order = createOrder(address, items, current, coupon, request.note());

        Payment payment = paymentService.buildPayment(order, qr ? VietQr.METHOD : "COD");
        List<InventoryLog> logs = inventoryService.buildOrderLogs(order.getOrderId(), order.getOrderItems(), false);
        OrderDAO.placeOrder(order, payment, cart.getCartId(), logs);

        return new CheckoutResponse(order.getOrderId(), current.unitPrices(), subtotal, shipping, discount, total);
    }
}
