package sportshop.service.cart;

import sportshop.dao.cart.CartDAO;
import sportshop.dto.cart.CartItemResponse;
import sportshop.dto.cart.CartResponse;
import sportshop.model.cart.Cart;
import sportshop.model.cart.CartItem;
import sportshop.dao.admin.InventoryLogDAO;
import sportshop.model.product.ProductVariant;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class CartService {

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
        return CartDAO.readCart(customerId, this::buildResponse);
    }

    public CartResponse addToCart(String customerId, String variantId, int quantity) {
        requireCustomerId(customerId);
        requireQuantity(quantity);
        if (variantId == null || variantId.isBlank()) {
            throw new IllegalArgumentException("Thiếu variantId");
        }

        return CartDAO.changeCart(customerId, variantId, true, (cart, variant) -> {
            if (variant == null) {
                throw new NotFoundException("Không tìm thấy biến thể: " + variantId);
            }
            if (variant.getProduct() != null && !variant.getProduct().isActive()) {
                throw new IllegalArgumentException("Sản phẩm đã ẩn, không thể thêm vào giỏ");
            }

            CartItem existing = findItem(cart, variantId);
            int nextQty = (existing != null ? existing.getQuantity() : 0) + quantity;
            if (nextQty > resolveStock(variant)) {
                throw new OutOfStockException("Số lượng vượt tồn kho");
            }

            if (existing != null) {
                existing.setQuantity(nextQty);
            } else {
                CartItem item = new CartItem();
                item.setVariant(variant);
                item.setQuantity(nextQty);
                cart.addItem(item);
            }

            return buildResponse(cart);
        });
    }

    public CartResponse updateQuantity(String customerId, String variantId, int quantity) {
        requireCustomerId(customerId);
        requireQuantity(quantity);
        if (variantId == null || variantId.isBlank()) {
            throw new IllegalArgumentException("Thiếu variantId");
        }

        return CartDAO.changeCart(customerId, variantId, false, (cart, variant) -> {
            if (cart == null) {
                throw new NotFoundException("Không tìm thấy giỏ hàng");
            }

            CartItem target = findItem(cart, variantId);
            if (target == null) {
                throw new NotFoundException("Biến thể không có trong giỏ hàng");
            }

            if (variant == null) {
                throw new NotFoundException("Không tìm thấy biến thể: " + variantId);
            }
            if (quantity > resolveStock(variant)) {
                throw new OutOfStockException("Số lượng vượt tồn kho");
            }

            target.setQuantity(quantity);
            return buildResponse(cart);
        });
    }

    public CartResponse removeFromCart(String customerId, String variantId) {
        requireCustomerId(customerId);
        if (variantId == null || variantId.isBlank()) {
            throw new IllegalArgumentException("Thiếu variantId");
        }

        return CartDAO.changeCart(customerId, null, false, (cart, variant) -> {
            if (cart == null) {
                return new CartResponse(null, List.of(), 0, BigDecimal.ZERO);
            }
            if (cart.getCartItems() != null) {
                cart.getCartItems().removeIf(ci -> variantId.equals(ci.getVariantId()));
            }
            return buildResponse(cart);
        });
    }

    public List<CartItem> loadSelected(String customerId, List<String> ids) {
        requireCustomerId(customerId);
        if (ids == null || ids.isEmpty()) return List.of();
        List<String> selected = cleanIds(ids);
        return CartDAO.readCart(customerId, cart -> {
            if (cart == null) return List.of();
            return cart.getCartItems().stream()
                    .filter(item -> selected.contains(item.getVariantId())).toList();
        });
    }

    public int removeSelected(String customerId, List<String> ids) {
        requireCustomerId(customerId);
        if (ids == null || ids.isEmpty()) return 0;
        List<String> selected = cleanIds(ids);
        return CartDAO.changeCart(customerId, null, false, (cart, variant) -> {
            if (cart == null) return 0;
            int before = cart.getCartItems().size();
            cart.getCartItems().removeIf(item -> selected.contains(item.getVariantId()));
            return before - cart.getCartItems().size();
        });
    }

    private List<String> cleanIds(List<String> ids) {
        return ids.stream().filter(Objects::nonNull).map(String::trim).distinct().toList();
    }

    private CartItem findItem(Cart cart, String variantId) {
        if (cart.getCartItems() == null) return null;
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
        return InventoryLogDAO.getTotalQuantityChange(v.getVariantId());
    }
}
