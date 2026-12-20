package sportshop.dao.cart;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;

import sportshop.model.cart.CartItem;
import sportshop.util.DBUtil;
import sportshop.model.cart.Cart;
import sportshop.model.product.ProductVariant;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.BiFunction;
import java.util.function.Function;
import sportshop.model.customer.Customer;

public class CartDAO {
    private static void validate(CartItem item) {
        if (item == null || item.getVariantId() == null || item.getVariantId().isBlank() || item.getQuantity() <= 0)
            throw new IllegalArgumentException("Invalid cart item or quantity");
    }

    public static boolean delete(String cartId) {
        if (cartId == null) return false;
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            Cart cart = em.find(Cart.class, cartId);
            if (cart == null) {
                trans.rollback();
                return false;
            }
            em.remove(cart);
            trans.commit();
            return true;
        } catch (RuntimeException e) {
            if (trans.isActive()) trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public static void insert(Cart cart) {
        cart.getCartItems().forEach(CartDAO::validate);
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            em.persist(cart);
            trans.commit();
        } catch (Exception e) {
            if (trans.isActive()) { trans.rollback(); }
            throw new RuntimeException("Lỗi khi thêm cart: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    public static void update(Cart cart) {
        cart.getCartItems().forEach(CartDAO::validate);
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            em.merge(cart);
            trans.commit();
        } catch (Exception e) {
            if (trans.isActive()) { trans.rollback(); }
            throw new RuntimeException("Lỗi khi update cart: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    public static Cart findById(String cartId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            return em.find(Cart.class, cartId);
        } finally {
            em.close();
        }
    }

    public static Cart findByCustomerId(String customerId) {
        return readCart(customerId, cart -> cart);
    }

    // Đọc cả sản phẩm và ảnh khi các quan hệ LAZY vẫn còn truy cập được.
    public static <T> T readCart(String customerId, Function<Cart, T> read) {
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            return read.apply(findByCustomerId(em, customerId));
        }
    }

    // Chỉ tạo giỏ mới khi thêm sản phẩm lần đầu.
    public static <T> T changeCart(String customerId, String variantId, boolean create,
                                   BiFunction<Cart, ProductVariant, T> change) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            Cart cart = findByCustomerId(em, customerId);
            if (cart == null && create) {
                cart = new Cart(UUID.randomUUID().toString());
                cart.setCustomer(em.getReference(Customer.class, customerId));
                em.persist(cart);
            }
            ProductVariant variant = variantId == null ? null : em.find(ProductVariant.class, variantId);
            T result = change.apply(cart, variant);
            trans.commit();
            return result;
        } catch (RuntimeException e) {
            if (trans.isActive()) trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public static void addItem(String cartId, CartItem item) {
        validate(item);
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            Cart cart = em.find(Cart.class, cartId);
            if (cart == null) {
                throw new IllegalArgumentException("Không thể tìm thấy giỏ hàng: " + cartId);
            }

            if (cart.getCartItems() == null) { cart.setCartItems(new ArrayList<>()); }

            boolean merged = false;
            for (CartItem sp : cart.getCartItems()) {
                if (sp.getVariantId() != null && sp.getVariantId().equals(item.getVariantId())) {
                    sp.setQuantity(Math.addExact(sp.getQuantity(), item.getQuantity()));
                    merged = true;
                    break;
                }
            }
            if (!merged) {
                CartItem line = new CartItem();
                line.setVariant(em.getReference(ProductVariant.class, item.getVariantId()));
                line.setQuantity(item.getQuantity());
                cart.addItem(line);
            }

            em.merge(cart);
            trans.commit();
        } catch (Exception e) {
            if (trans.isActive()) { trans.rollback(); }
            throw new RuntimeException("Lỗi khi thêm sản phẩm vào giỏ hàng: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    public static void updateQuantity(String cartId,CartItem item,int quantity) {
        if (quantity <= 0) { throw new IllegalArgumentException("Số lượng phải lớn hơn 0"); }

        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            Cart cart = em.find(Cart.class, cartId);
            if (cart == null) {
                throw new IllegalArgumentException("Không thể tìm thấy giỏ hàng: " + cartId);
            }

            if (cart.getCartItems() != null && item != null && item.getVariantId() != null) {
                String itemVariantId = item.getVariantId();
                for (CartItem sp : cart.getCartItems()) {
                    if (itemVariantId.equals(sp.getVariantId())) {
                        sp.setQuantity(quantity);
                        break;
                    }
                }
            }

            em.merge(cart);
            trans.commit();
        } catch (Exception e) {
            if (trans.isActive()) { trans.rollback(); }
            throw new RuntimeException("Lỗi khi cập nhật số lượng: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    public static void removeItem(String cartId,CartItem item) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            Cart cart = em.find(Cart.class, cartId);
            if (cart == null) {
                throw new IllegalArgumentException("Không thể tìm thấy giỏ hàng: " + cartId);
            }

            if (cart.getCartItems() != null && item != null && item.getVariantId() != null) {
                String itemVariantId = item.getVariantId();
                cart.getCartItems().removeIf(cartItem -> itemVariantId.equals(cartItem.getVariantId()));
            }

            em.merge(cart);
            trans.commit();
        } catch (Exception e) {
            if (trans.isActive()) { trans.rollback(); }
            throw new RuntimeException("Lỗi khi xóa item: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    public static void clearCart(String cartId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            Cart cart = em.find(Cart.class, cartId);
            if (cart == null) {
                throw new IllegalArgumentException("Không thể tìm thấy giỏ hàng: " + cartId);
            }

            if (cart.getCartItems() != null) { cart.getCartItems().clear(); }

            em.merge(cart);
            trans.commit();
        } catch (Exception e) {
            if (trans.isActive()) { trans.rollback(); }
            throw new RuntimeException("Lỗi khi xóa giỏ hàng" + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    public static List<CartItem> findItems(String cartId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            Cart cart = em.find(Cart.class, cartId);
            if (cart == null || cart.getCartItems() == null) { return new ArrayList<>(); }
            return new ArrayList<>(cart.getCartItems());
        } finally {
            em.close();
        }
    }

    public static Cart findByCustomerId(EntityManager em, String customerId) {
        if (em == null || customerId == null || customerId.isBlank()) return null;
        List<Cart> result = em.createQuery(
                        "SELECT c FROM Cart c WHERE c.customer.userId = :customerId", Cart.class)
                .setParameter("customerId", customerId)
                .getResultList();
        return result.isEmpty() ? null : result.get(0);
    }

    public static List<CartItem> findItemsLocked(EntityManager em, String cartId, List<String> variantIds) {
        if (em == null || cartId == null || variantIds == null || variantIds.isEmpty()) {
            return List.of();
        }
        return em.createQuery(
                        "SELECT ci FROM CartItem ci WHERE ci.cart.cartId = :cartId AND ci.id.variantId IN :ids",
                        CartItem.class)
                .setParameter("cartId", cartId)
                .setParameter("ids", variantIds)
                .setLockMode(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
                .getResultList();
    }

    public static int deleteItems(EntityManager em, String cartId, List<String> variantIds) {
        if (em == null || cartId == null || variantIds == null || variantIds.isEmpty()) {
            return 0;
        }
        return em.createQuery(
                        "DELETE FROM CartItem ci WHERE ci.cart.cartId = :cartId AND ci.id.variantId IN :ids")
                .setParameter("cartId", cartId)
                .setParameter("ids", variantIds)
                .executeUpdate();
    }
}
