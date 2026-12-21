package sportshop.service.cart;

import sportshop.dao.cart.CartDAO;
import sportshop.dto.cart.CartItemResponse;
import sportshop.dto.cart.CartResponse;
import sportshop.model.cart.Cart;
import sportshop.model.cart.CartItem;
import sportshop.dao.product.ProductVariantDAO;
import sportshop.service.admin.InventoryService;
import sportshop.model.product.ProductVariant;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class CartService {
    private final InventoryService inventoryService = new InventoryService();

    public static class OutOfStockException extends RuntimeException {
        public OutOfStockException(String message) { super(message); }
    }

    public static class NotFoundException extends RuntimeException {
        public NotFoundException(String message) { super(message); }
    }

    private void requireCustomerId(String customerId) {
        if (customerId == null || customerId.isBlank()) {
            throw new IllegalArgumentException("Thiếu mã khách hàng");
        }
    }

    private void requireQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Số lượng phải lớn hơn 0");
        }
    }

    public CartResponse getCart(String customerId) {
        requireCustomerId(customerId);
        return buildResponse(CartDAO.findByCustomerId(customerId));
    }

    public CartResponse addToCart(String customerId, String variantId, int quantity) {
        requireCustomerId(customerId);
        requireQuantity(quantity);
        ProductVariant variant = getVariant(variantId);
        CartItem item = findItem(CartDAO.findByCustomerId(customerId), variantId);
        int oldQuantity = item == null ? 0 : item.getQuantity();
        int newQuantity = Math.addExact(oldQuantity, quantity);
        return saveItem(customerId, variant, oldQuantity, newQuantity);
    }

    public CartResponse updateQuantity(String customerId, String variantId, int quantity) {
        requireCustomerId(customerId);
        requireQuantity(quantity);
        ProductVariant variant = getVariant(variantId);
        CartItem item = findItem(CartDAO.findByCustomerId(customerId), variantId);
        if (item == null) throw new NotFoundException("Biến thể không có trong giỏ hàng");
        return saveItem(customerId, variant, item.getQuantity(), quantity);
    }

    private ProductVariant getVariant(String variantId) {
        if (variantId == null || variantId.isBlank()) {
            throw new IllegalArgumentException("Thiếu variantId");
        }
        ProductVariant variant = ProductVariantDAO.findDetailById(variantId);
        if (variant == null) throw new NotFoundException("Không tìm thấy biến thể: " + variantId);
        if (variant.getProduct() == null || !variant.getProduct().isActive()) {
            throw new IllegalArgumentException("Sản phẩm đã ngừng bán");
        }
        return variant;
    }

    private CartResponse saveItem(String customerId, ProductVariant variant, int oldQuantity, int quantity) {
        if (quantity > resolveStock(variant)) {
            throw new OutOfStockException("Số lượng vượt tồn kho");
        }
        CartDAO.saveItem(customerId, variant.getVariantId(), oldQuantity, quantity);
        return getCart(customerId);
    }

    public CartResponse removeFromCart(String customerId, String variantId) {
        if (variantId == null || variantId.isBlank()) {
            throw new IllegalArgumentException("Thiếu variantId");
        }
        removeSelected(customerId, List.of(variantId));
        return getCart(customerId);
    }

    public List<CartItem> loadSelected(String customerId, List<String> ids) {
        requireCustomerId(customerId);
        if (ids == null || ids.isEmpty()) return List.of();
        Cart cart = CartDAO.findByCustomerId(customerId);
        if (cart == null) return List.of();
        List<String> selected = cleanIds(ids);
        return cart.getCartItems().stream()
                .filter(item -> selected.contains(item.getVariantId())).toList();
    }

    public int removeSelected(String customerId, List<String> ids) {
        requireCustomerId(customerId);
        if (ids == null || ids.isEmpty()) return 0;
        return CartDAO.removeItems(customerId, cleanIds(ids));
    }

    private List<String> cleanIds(List<String> ids) {
        return ids.stream().filter(Objects::nonNull).map(String::trim).distinct().toList();
    }

    private CartItem findItem(Cart cart, String variantId) {
        if (cart == null || cart.getCartItems() == null) return null;
        for (CartItem ci : cart.getCartItems()) {
            if (variantId.equals(ci.getVariantId())) {
                return ci;
            }
        }
        return null;
    }

    private CartResponse buildResponse(Cart cart) {
        if (cart == null) return new CartResponse(null, List.of(), 0, BigDecimal.ZERO);
        List<CartItemResponse> items = new ArrayList<>();
        int totalUnits = 0;
        BigDecimal subtotal = BigDecimal.ZERO;

        if (cart.getCartItems() != null) {
            for (CartItem ci : cart.getCartItems()) {
                ProductVariant v = ci.getVariant();
                String productId = (v != null && v.getProduct() != null) ? v.getProduct().getProductId() : null;
                String name = (v != null && v.getProduct() != null) ? v.getProduct().getProductName() : null;
                String size = (v != null) ? v.getSize() : null;
                String color = (v != null) ? v.getColor() : null;
                String imageUrl = (v != null && v.getProductImages() != null && !v.getProductImages().isEmpty())
                        ? v.getProductImages().get(0).getImageUrl()
                        : null;

                BigDecimal unitPrice = (v != null) ? BigDecimal.valueOf(v.getPrice()) : BigDecimal.ZERO;
                int qty = ci.getQuantity();
                BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(qty));
                long stock = (v != null) ? resolveStock(v) : 0L;

                items.add(new CartItemResponse(
                        ci.getVariantId(), productId, name, size, color, imageUrl,
                        unitPrice, qty, lineTotal, stock
                ));
                totalUnits += qty;
                subtotal = subtotal.add(lineTotal);
            }
        }
        return new CartResponse(cart.getCartId(), items, totalUnits, subtotal);
    }

    private long resolveStock(ProductVariant v) {
        return inventoryService.getStock(v.getVariantId());
    }
}
