package sportshop.service.order;

import sportshop.dao.admin.InventoryLogDAO;
import sportshop.dao.cart.CartDAO;
import sportshop.dao.customer.AddressDAO;

import sportshop.dao.order.CouponDAO;
import sportshop.dao.order.OrderDAO;
import sportshop.dao.product.ProductVariantDAO;
import sportshop.dto.order.*;
import sportshop.model.admin.InventoryLog;
import sportshop.model.cart.*;
import sportshop.model.customer.Address;
import sportshop.model.order.*;
import sportshop.model.product.ProductVariant;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

public class CheckoutService {

    private final PaymentService paymentService;
    private final AddressDAO addressDAO;
    private final CartDAO cartDAO;

    public CheckoutService(PaymentService paymentService) {
        this.paymentService = paymentService;
        this.addressDAO = new AddressDAO();
        this.cartDAO = new CartDAO();
    }

    private void validateRequest(CheckoutRequest request) {

        if (request == null) {
            throw new IllegalArgumentException("Du lieu khong hop le!");
        }

        if (request.addressId() == null) {
            throw new IllegalArgumentException("Du lieu khong hop le!");
        }

        if (request.selectedVariantIds() == null || request.selectedVariantIds().isEmpty()) {
            throw new IllegalArgumentException("Du lieu khong hop le!");
        }

        if (!"COD".equalsIgnoreCase(request.paymentMethod())) {
            throw new IllegalArgumentException("Du lieu khong hop le!");
        }

        if (request.note() == null) {
            throw new IllegalArgumentException("Du lieu khong hop le!");
        }
    }

    private Address getAddress(String customerId, String addressId) {
        
        Address address = AddressDAO.findById(addressId);

        if (address == null) {
            throw new IllegalArgumentException("Du lieu khong hop le!");
        }

        if (address.getCustomerId() == null) {
            throw new IllegalArgumentException("Du lieu khong hop le!");
        }

        return address;
    }

    private Cart getCart(String customerId) {
        Cart cart = CartDAO.findById(customerId);

        if (cart == null) {
            throw new IllegalArgumentException("Du lieu khong hop le!");
        }

        if (cart.getCartItems() == null || cart.getCartItems().isEmpty()) {
            throw new IllegalArgumentException("Du lieu khong hop le!");
        }

        return cart;
    }

    private List<CartItem> getCartItems(Cart cart, List<String> variantIds) {
        List<CartItem> cartItems = CartDAO.findItems(cart.getCartId());

        if (cartItems.isEmpty()) {
            throw new IllegalArgumentException("Du lieu khong hop le!");
        }

        List<CartItem> selectedCartItems = new ArrayList<>();

        for (CartItem item : cartItems) {

            if (variantIds.contains(item.getVariantId())) {
                if (item.getQuantity() <= 0) {
                    throw new IllegalArgumentException("Du lieu khong hop le!");
                }

                selectedCartItems.add(item);
            }
        }

        if (selectedCartItems.size() != variantIds.size()) {
            throw new IllegalArgumentException("Du lieu khong hop le!");
        }

        return selectedCartItems;
    }

    private ProductVariant getProductVariant(String variantId, int quantity) {
        ProductVariant productVariant = ProductVariantDAO.findById(variantId);

        if (productVariant == null) {
            throw new IllegalArgumentException("Du lieu khong hop le!");
        }

        if (!Double.isFinite(productVariant.getPrice()) || productVariant.getPrice() <= 0) {
            throw new IllegalArgumentException("Du lieu khong hop le!");
        }

        checkStock(variantId, quantity);

        return productVariant;
    }

    private void checkStock(String variantId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Du lieu khong hop le!");
        }

        long stock = InventoryLogDAO.getTotalQuantityChange(variantId);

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

            if (variant == null) {
                throw new IllegalArgumentException("Du lieu khong hop le!");
            }

            BigDecimal price = BigDecimal.valueOf(variant.getPrice());

            BigDecimal quantity = BigDecimal.valueOf(item.getQuantity());

            BigDecimal lineTotal = price.multiply(quantity);

            subtotal = subtotal.add(lineTotal);
        }
        return subtotal;
    }

    private BigDecimal calculateDiscount(Coupon coupon, BigDecimal subtotal) {
        BigDecimal discount = BigDecimal.ZERO;

        if (coupon == null) {
            return BigDecimal.ZERO;
        }

        Double value = coupon.getDiscountValue();

        if (value == null || !Double.isFinite(value) || value <= 0) {
            throw new IllegalArgumentException("Giá trị giảm giá không hợp lệ");
        }

        BigDecimal discountValue = BigDecimal.valueOf(value);

        if ("PERCENT".equals(coupon.getDiscountType())) {
            if (value > 100) {
                throw new IllegalArgumentException("Phần trăm giảm giá không hợp lệ");
            }
            discount = subtotal.multiply(discountValue)
                    .divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP);

        } else if ("FIXED".equals(coupon.getDiscountType())) {
            discount = discountValue;
        } else {
            throw new IllegalArgumentException("Du lieu khong hop le!");
        }

        return discount.min(subtotal);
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

            if (variant == null) {
                throw new IllegalArgumentException("Du lieu khong hop le!");
            }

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

    private void exportStock(Order order) {
        for (OrderItem item : order.getOrderItems()) {

            InventoryLog log= new InventoryLog(
                    UUID.randomUUID().toString(),
                    item.getVariantId(),
                    "EXPORT",
                    - item.getQuantity(),
                    order.getOrderId());

            InventoryLogDAO.insert(log);
        }
    }

    private void removePurchaseItems(Cart cart, List<CartItem> items) {
        for (CartItem item : items) {

            CartDAO.removeItem(cart.getCartId(), item);
        }
    }

    public CheckoutResponse preview(String customerId, CheckoutRequest request) {
        validateRequest(request);

        getAddress(customerId, request.addressId());

        Cart cart = getCart(customerId);

        List<CartItem> items = getCartItems(cart, request.selectedVariantIds());

        Map<String, ProductVariant> variants = new HashMap<>();

        for (CartItem item : items) {
            ProductVariant variant = getProductVariant(item.getVariantId(), item.getQuantity());
            variants.put(item.getVariantId(), variant);
        }

        BigDecimal subtotal = calculateSubtotal(items, variants);
        Coupon coupon = CouponDAO.findByCode(request.couponCode());
        BigDecimal discount = calculateDiscount(coupon, subtotal);
        BigDecimal shipping = calculateShipping(subtotal);
        BigDecimal total = calculateTotal(subtotal, discount, shipping);

        return new CheckoutResponse(null, subtotal, shipping, discount, total);
    }

    public CheckoutResponse placeOrder(String customerId, CheckoutRequest request) {
        validateRequest(request);

        Address address = getAddress(customerId, request.addressId());

        Cart cart = getCart(customerId);

        List<CartItem> items = getCartItems(
                cart,
                request.selectedVariantIds());

        Map<String, ProductVariant> variants = new HashMap<>();

        for (CartItem item : items) {

            ProductVariant variant = getProductVariant(
                    item.getVariantId(),
                    item.getQuantity());

                variants.put(item.getVariantId(), variant);
            }

        BigDecimal subtotal = calculateSubtotal(items, variants);
        Coupon coupon = CouponDAO.findByCode(request.couponCode());
        BigDecimal discount = calculateDiscount(coupon, subtotal);
        BigDecimal shipping = calculateShipping(subtotal);
        BigDecimal total = calculateTotal(subtotal, discount, shipping);

        Order order = createOrder(address, items, variants, coupon, total, request.note());

        OrderDAO.insert(order);
        exportStock(order);

        paymentService.createCod(order);

        removePurchaseItems(cart, items);

        return new CheckoutResponse(order.getOrderId(), subtotal, shipping, discount, total);
    }
}
