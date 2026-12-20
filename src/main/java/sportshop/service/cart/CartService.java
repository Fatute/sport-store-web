package sportshop.service.cart;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import sportshop.dao.cart.CartDAO;
import sportshop.dto.cart.CartItemResponse;
import sportshop.dto.cart.CartResponse;
import sportshop.model.cart.Cart;
import sportshop.model.cart.CartItem;
import sportshop.model.customer.Customer;
import sportshop.model.product.ProductVariant;
import sportshop.util.DBUtil;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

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
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            Cart cart = CartDAO.findByCustomerId(em, customerId);
            if (cart == null) {
                return new CartResponse(null, List.of(), 0, BigDecimal.ZERO);
            }
            return buildResponse(em, cart);
        } finally {
            em.close();
        }
    }

    public CartResponse addToCart(String customerId, String variantId, int quantity) {
        requireCustomerId(customerId);
        requireQuantity(quantity);
        if (variantId == null || variantId.isBlank()) {
            throw new IllegalArgumentException("Thiếu variantId");
        }

        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            Cart cart = CartDAO.findByCustomerId(em, customerId);
            if (cart == null) {
                cart = new Cart(UUID.randomUUID().toString());
                cart.setCustomer(em.getReference(Customer.class, customerId));
                em.persist(cart);
            }

            ProductVariant variant = em.find(ProductVariant.class, variantId);
            if (variant == null) {
                throw new NotFoundException("Không tìm thấy biến thể: " + variantId);
            }
            if (variant.getProduct() != null && !variant.getProduct().isActive()) {
                throw new IllegalArgumentException("Sản phẩm đã ẩn, không thể thêm vào giỏ");
            }

            CartItem existing = findItem(cart, variantId);
            int nextQty = (existing != null ? existing.getQuantity() : 0) + quantity;
            if (nextQty > resolveStock(em, variant)) {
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

            em.merge(cart);
            em.flush();
            CartResponse res = buildResponse(em, cart);
            trans.commit();
            return res;
        } catch (RuntimeException e) {
            if (trans.isActive()) trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public CartResponse updateQuantity(String customerId, String variantId, int quantity) {
        requireCustomerId(customerId);
        requireQuantity(quantity);
        if (variantId == null || variantId.isBlank()) {
            throw new IllegalArgumentException("Thiếu variantId");
        }

        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            Cart cart = CartDAO.findByCustomerId(em, customerId);
            if (cart == null) {
                throw new NotFoundException("Không tìm thấy giỏ hàng");
            }

            CartItem target = findItem(cart, variantId);
            if (target == null) {
                throw new NotFoundException("Biến thể không có trong giỏ hàng");
            }

            ProductVariant variant = em.find(ProductVariant.class, variantId);
            if (variant == null) {
                throw new NotFoundException("Không tìm thấy biến thể: " + variantId);
            }
            if (quantity > resolveStock(em, variant)) {
                throw new OutOfStockException("Số lượng vượt tồn kho");
            }

            target.setQuantity(quantity);
            em.merge(cart);
            em.flush();
            CartResponse res = buildResponse(em, cart);
            trans.commit();
            return res;
        } catch (RuntimeException e) {
            if (trans.isActive()) trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public CartResponse removeFromCart(String customerId, String variantId) {
        requireCustomerId(customerId);
        if (variantId == null || variantId.isBlank()) {
            throw new IllegalArgumentException("Thiếu variantId");
        }

        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            Cart cart = CartDAO.findByCustomerId(em, customerId);
            if (cart == null) {
                trans.commit();
                return new CartResponse(null, List.of(), 0, BigDecimal.ZERO);
            }
            if (cart.getCartItems() != null) {
                cart.getCartItems().removeIf(ci -> variantId.equals(ci.getVariantId()));
            }
            em.merge(cart);
            em.flush();
            CartResponse res = buildResponse(em, cart);
            trans.commit();
            return res;
        } catch (RuntimeException e) {
            if (trans.isActive()) trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    // Hàm nội bộ cho TV04: không tự commit hoặc đóng em.
    public List<CartItem> loadSelected(EntityManager em, String customerId, List<String> ids) {
        requireCustomerId(customerId);
        if (em == null || ids == null || ids.isEmpty()) {
            return List.of();
        }
        Cart cart = CartDAO.findByCustomerId(em, customerId);
        if (cart == null) {
            return List.of();
        }
        List<String> distinctIds = ids.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .distinct()
                .toList();
        return CartDAO.findItemsLocked(em, cart.getCartId(), distinctIds);
    }

    // Hàm nội bộ cho TV04: không tự commit hoặc đóng em.
    public int removeSelected(EntityManager em, String customerId, List<String> ids) {
        requireCustomerId(customerId);
        if (em == null || ids == null || ids.isEmpty()) {
            return 0;
        }
        Cart cart = CartDAO.findByCustomerId(em, customerId);
        if (cart == null) {
            return 0;
        }
        List<String> distinctIds = ids.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .distinct()
                .toList();
        return CartDAO.deleteItems(em, cart.getCartId(), distinctIds);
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

    private CartResponse buildResponse(EntityManager em, Cart cart) {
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
                long stock = (v != null) ? resolveStock(em, v) : 0L;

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

    private long resolveStock(EntityManager em, ProductVariant v) {
        // TODO: nối với nguồn tồn kho của TV05
        return 0L;
    }
}
