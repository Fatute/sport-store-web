package sportshop.service.cart;

import jakarta.persistence.EntityManager;
import sportshop.dao.DaoSupport;
import sportshop.dao.cart.CartDAO;
import sportshop.dto.cart.CartItemResponse;
import sportshop.dto.cart.CartResponse;
import sportshop.model.cart.Cart;
import sportshop.model.cart.CartItem;
import sportshop.model.product.ProductVariant;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class CartService {

    public static class OutOfStockException extends RuntimeException {
        public OutOfStockException(String message) {
            super(message);
        }
    }

    public static class NotFoundException extends RuntimeException {
        public NotFoundException(String message) {
            super(message);
        }
    }

    public CartResponse getCart(String customerId) {
        requireCustomerId(customerId);
        return DaoSupport.read(em -> {
            Cart cart = CartDAO.findByCustomerId(em, customerId);
            if (cart == null) {
                return new CartResponse(null, List.of(), 0, BigDecimal.ZERO);
            }
            return buildResponse(em, cart);
        });
    }

    public CartResponse addToCart(String customerId, String variantId, int quantity) {
        requireCustomerId(customerId);
        if (variantId == null || variantId.isBlank() || quantity <= 0) {
            throw new IllegalArgumentException("variantId hoặc quantity không hợp lệ");
        }

        return DaoSupport.write(em -> {
            Cart cart = CartDAO.findByCustomerId(em, customerId);
            if (cart == null) {
                cart = new Cart();

                cart.setCartId(java.util.UUID.randomUUID().toString());
                cart.setCustomer(em.getReference(sportshop.model.customer.Customer.class, customerId));
                cart.setCartItems(new ArrayList<>());
                em.persist(cart);
                em.flush();
            }

            ProductVariant variant = em.find(ProductVariant.class, variantId);
            if (variant == null) {
                throw new NotFoundException("Không tìm thấy biến thể: " + variantId);
            }
            // Kiểm tra sản phẩm ẩn (đổi getter nếu model dùng tên khác)
            if (variant.getProduct() != null && !variant.getProduct().isActive()) {
                throw new IllegalArgumentException("Sản phẩm đã ẩn, không thể thêm vào giỏ");
            }

            long stock = resolveStock(em, variant);
            int currentQty = 0;
            CartItem existing = null;
            if (cart.getCartItems() != null) {
                for (CartItem ci : cart.getCartItems()) {
                    if (variantId.equals(ci.getVariantId())) {
                        existing = ci;
                        currentQty = ci.getQuantity();
                        break;
                    }
                }
            }

            int nextQty = Math.addExact(currentQty, quantity);
            if (nextQty > stock) {
                throw new OutOfStockException("Số lượng vượt tồn kho");
            }

            if (existing != null) {
                existing.setQuantity(nextQty);
            } else {
                CartItem line = new CartItem();
                line.setVariant(variant);
                line.setQuantity(nextQty);
                cart.addItem(line);
            }

            em.merge(cart);
            em.flush();
            return buildResponse(em, cart);
        });
    }

    public CartResponse updateQuantity(String customerId, String variantId, int quantity) {
        requireCustomerId(customerId);
        if (variantId == null || variantId.isBlank() || quantity <= 0) {
            throw new IllegalArgumentException("Số lượng phải là số nguyên dương");
        }

        return DaoSupport.write(em -> {
            Cart cart = CartDAO.findByCustomerId(em, customerId);
            if (cart == null) {
                throw new NotFoundException("Không tìm thấy giỏ hàng");
            }

            CartItem target = null;
            if (cart.getCartItems() != null) {
                for (CartItem ci : cart.getCartItems()) {
                    if (variantId.equals(ci.getVariantId())) {
                        target = ci;
                        break;
                    }
                }
            }
            if (target == null) {
                throw new NotFoundException("Biến thể không có trong giỏ hàng");
            }

            ProductVariant variant = em.find(ProductVariant.class, variantId);
            if (variant == null) {
                throw new NotFoundException("Không tìm thấy biến thể: " + variantId);
            }
            long stock = resolveStock(em, variant);
            if (quantity > stock) {
                throw new OutOfStockException("Số lượng vượt tồn kho");
            }

            target.setQuantity(quantity);
            em.merge(cart);
            em.flush();
            return buildResponse(em, cart);
        });
    }

    public CartResponse removeFromCart(String customerId, String variantId) {
        requireCustomerId(customerId);
        if (variantId == null || variantId.isBlank()) {
            throw new IllegalArgumentException("Thiếu variantId");
        }

        return DaoSupport.write(em -> {
            Cart cart = CartDAO.findByCustomerId(em, customerId);
            if (cart == null) {
                return new CartResponse(null, List.of(), 0, BigDecimal.ZERO);
            }
            if (cart.getCartItems() != null) {
                cart.getCartItems().removeIf(ci -> variantId.equals(ci.getVariantId()));
            }
            em.merge(cart);
            em.flush();
            return buildResponse(em, cart);
        });
    }

    /** Hàm nội bộ cho TV04: đọc và khóa đúng các dòng cần mua (không commit/đóng em). */
    public List<CartItem> loadSelected(EntityManager em, String customerId, List<String> variantIds) {
        requireCustomerId(customerId);
        if (em == null || variantIds == null || variantIds.isEmpty()) {
            return List.of();
        }
        Cart cart = CartDAO.findByCustomerId(em, customerId);
        if (cart == null) {
            return List.of();
        }
        List<String> distinctIds = variantIds.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .distinct()
                .toList();
        return CartDAO.findItemsLocked(em, cart.getCartId(), distinctIds);
    }

    /** Hàm nội bộ cho TV04: xóa các dòng đã mua, trả số dòng thực xóa (không commit/đóng em). */
    public int removeSelected(EntityManager em, String customerId, List<String> variantIds) {
        requireCustomerId(customerId);
        if (em == null || variantIds == null || variantIds.isEmpty()) {
            return 0;
        }
        Cart cart = CartDAO.findByCustomerId(em, customerId);
        if (cart == null) {
            return 0;
        }
        List<String> distinctIds = variantIds.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .distinct()
                .toList();
        return CartDAO.deleteItems(em, cart.getCartId(), distinctIds);
    }

    /** Hỗ trợ CouponService.validate tính lại tiền các dòng được chọn từ DB. */
    public BigDecimal calculateSelectedSubtotal(String customerId, List<String> variantIds) {
        requireCustomerId(customerId);
        if (variantIds == null || variantIds.isEmpty()) {
            return BigDecimal.ZERO;
        }
        return DaoSupport.read(em -> {
            Cart cart = CartDAO.findByCustomerId(em, customerId);
            if (cart == null || cart.getCartItems() == null) {
                return BigDecimal.ZERO;
            }
            Map<String, CartItem> byVariant = new LinkedHashMap<>();
            for (CartItem ci : cart.getCartItems()) {
                byVariant.put(ci.getVariantId(), ci);
            }
            BigDecimal sum = BigDecimal.ZERO;
            for (String vid : variantIds.stream().filter(Objects::nonNull).distinct().toList()) {
                CartItem ci = byVariant.get(vid);
                if (ci != null) {
                    BigDecimal price = resolveUnitPrice(ci.getVariant());
                    sum = sum.add(price.multiply(BigDecimal.valueOf(ci.getQuantity())));
                }
            }
            return sum;
        });
    }

    private CartResponse buildResponse(EntityManager em, Cart cart) {
        List<CartItemResponse> items = new ArrayList<>();
        int totalUnits = 0;
        BigDecimal subtotal = BigDecimal.ZERO;

        if (cart.getCartItems() != null) {
            for (CartItem ci : cart.getCartItems()) {
                ProductVariant v = ci.getVariant();
                String variantId = ci.getVariantId();
                String productId = (v != null && v.getProduct() != null) ? v.getProduct().getProductId() : null;
                String name = (v != null && v.getProduct() != null) ? v.getProduct().getProductName() : null;
                String size = (v != null) ? v.getSize() : null;
                String color = (v != null) ? v.getColor() : null;
                String imageUrl = (v != null && v.getProductImages() != null && !v.getProductImages().isEmpty()) ? v.getProductImages().get(0).getImageUrl() : null;

                BigDecimal unitPrice = resolveUnitPrice(v);
                int qty = ci.getQuantity();
                BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(qty));
                long stock = (v != null) ? resolveStock(em, v) : 0L;

                items.add(new CartItemResponse(
                        variantId, productId, name, size, color, imageUrl,
                        unitPrice, qty, lineTotal, stock
                ));
                totalUnits += qty;
                subtotal = subtotal.add(lineTotal);
            }
        }
        return new CartResponse(cart.getCartId(), items, totalUnits, subtotal);
    }

    private BigDecimal resolveUnitPrice(ProductVariant v) {
        if (v == null) return BigDecimal.ZERO;
        return BigDecimal.valueOf(v.getPrice());
    }

    private long resolveStock(EntityManager em, ProductVariant v) {
        // Đổi theo nguồn tồn kho của TV05 (ví dụ InventoryDAO / v.getStock())
        return 0L;
    }

    private static void requireCustomerId(String customerId) {
        if (customerId == null || customerId.isBlank()) {
            throw new IllegalArgumentException("Missing customerId");
        }
    }
}
