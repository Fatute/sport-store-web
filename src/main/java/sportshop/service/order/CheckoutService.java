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

        if (!"COD".equalsIgnoreCase(request.paymentMethod())
                && !(VietQr.METHOD.equals(request.paymentMethod()) && VietQr.enabled())) {
            throw new IllegalArgumentException("Phương thức thanh toán chưa khả dụng. Vui lòng chọn COD.");
        }

        if (request.note() == null) {
            throw new IllegalArgumentException("Thiếu trường ghi chú");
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

    private Cart getCart(String customerId) {
        Cart cart = CartDAO.findByCustomerId(customerId);

        if (cart == null) {
            throw new IllegalArgumentException("Không tìm thấy giỏ hàng");
        }

        return cart;
    }

    private List<CartItem> getCartItems(Cart cart, List<String> variantIds) {
        List<CartItem> cartItems = cart.getCartItems();

        if (cartItems.isEmpty()) {
            throw new IllegalArgumentException("Giỏ hàng trống");
        }

        List<CartItem> selectedCartItems = new ArrayList<>();

        for (CartItem item : cartItems) {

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

    private BigDecimal calculateSubtotal(List<CartItem> items, Map<String, ProductVariant> variants) {
        BigDecimal subtotal = BigDecimal.ZERO;

        for (CartItem item : items) {
            ProductVariant variant = variants.get(item.getVariantId());

            BigDecimal price = BigDecimal.valueOf(variant.getPrice());

            BigDecimal quantity = BigDecimal.valueOf(item.getQuantity());

            BigDecimal lineTotal = price.multiply(quantity);

            subtotal = subtotal.add(lineTotal);
        }
        return subtotal;
    }

    private BigDecimal calculateShipping(BigDecimal subtotal) {
        if (subtotal.compareTo(BigDecimal.valueOf(500000)) >= 0) {
            return BigDecimal.ZERO;
        }

        return BigDecimal.valueOf(30000);
    }

    private BigDecimal calculateTotal(BigDecimal subtotal, BigDecimal discount, BigDecimal shipping) {
        return subtotal.add(shipping).subtract(discount);
    }

    private Order createOrder(Address address, List<CartItem> items, Map<String, ProductVariant> variants, Coupon coupon, BigDecimal total, String note) {
        Order order = new Order();

        order.setOrderId(UUID.randomUUID().toString());
        order.setCustomer(address.getCustomer());
        order.setAddressId(address.getAddressId());
        order.setCoupon(coupon);
        order.setTotalAmount(total);
        order.setStatus("PENDING");
        order.setNote(note);

        for (CartItem item : items) {
            ProductVariant variant = variants.get(item.getVariantId());

            OrderItem orderItem = new OrderItem(
                    UUID.randomUUID().toString(),
                    item.getVariantId(),
                    item.getQuantity(),
                    variant.getPrice()
            );

            order.addOrderItem(orderItem);
        }

        return order;
    }

    public CheckoutResponse preview(String customerId, CheckoutRequest request) {
        return checkout(customerId, request, false);
    }

    public CheckoutResponse placeOrder(String customerId, CheckoutRequest request) {
        return checkout(customerId, request, true);
    }

    private CheckoutResponse checkout(String customerId, CheckoutRequest request, boolean placeOrder) {
        validateRequest(request);
        Address address = getAddress(customerId, request.addressId());
        Cart cart = getCart(customerId);
        List<CartItem> items = getCartItems(cart, request.selectedVariantIds());

        Map<String, ProductVariant> variants = new HashMap<>();
        for (CartItem item : items) {
            ProductVariant variant = getProductVariant(item.getVariantId(), item.getQuantity());
            variants.put(item.getVariantId(), variant);
        }

        BigDecimal subtotal = calculateSubtotal(items, variants);
        Coupon coupon = couponService.findValidCoupon(request.couponCode(), null);
        BigDecimal discount = couponService.calculateDiscount(coupon, subtotal);
        BigDecimal shipping = calculateShipping(subtotal);
        BigDecimal total = calculateTotal(subtotal, discount, shipping);
        boolean qr = VietQr.METHOD.equals(request.paymentMethod());
        if (qr) VietQr.amount(total);

        if (!placeOrder) {
            return new CheckoutResponse(null, subtotal, shipping, discount, total);
        }

        Order order = createOrder(address, items, variants, coupon, total, request.note());

        Payment payment = paymentService.buildPayment(order, qr ? VietQr.METHOD : "COD");
        List<InventoryLog> logs = inventoryService.buildOrderLogs(order.getOrderId(), order.getOrderItems(), false);
        OrderDAO.placeOrder(order, payment, cart.getCartId(), logs);

        return new CheckoutResponse(order.getOrderId(), subtotal, shipping, discount, total);
    }
}
