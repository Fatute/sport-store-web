package sportshop.dao.cart;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.LockModeType;
import sportshop.model.customer.Customer;

import sportshop.model.cart.CartItem;
import sportshop.model.cart.CartItemId;
import sportshop.util.DBUtil;
import sportshop.model.cart.Cart;
import sportshop.model.product.ProductVariant;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class CartDAO {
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
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            Cart cart = findByCustomerId(em, customerId);
            // Nạp dữ liệu cần hiển thị trước khi đóng EntityManager.
            if (cart != null) {
                for (CartItem item : cart.getCartItems()) {
                    ProductVariant variant = item.getVariant();
                    if (variant != null) {
                        variant.getProductImages().size();
                        if (variant.getProduct() != null) variant.getProduct().getProductName();
                    }
                }
            }
            return cart;
        }
    }

    // Ghi đúng một dòng, không ghi đè nếu giỏ đã thay đổi từ lúc Service đọc.
    public static void saveItem(String customerId, String variantId, int oldQuantity, int quantity) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            Cart cart = findByCustomerId(em, customerId);
            if (cart == null) {
                cart = new Cart(UUID.randomUUID().toString());
                cart.setCustomer(em.getReference(Customer.class, customerId));
                em.persist(cart);
            }
            CartItem item = findForUpdate(em, cart.getCartId(), variantId);
            int currentQuantity = item == null ? 0 : item.getQuantity();
            if (currentQuantity != oldQuantity) {
                throw new IllegalStateException("Giỏ hàng đã thay đổi, vui lòng tải lại");
            }
            if (item == null) {
                item = new CartItem();
                item.setVariant(em.getReference(ProductVariant.class, variantId));
                cart.addItem(item);
            }
            item.setQuantity(quantity);
            trans.commit();
        } catch (RuntimeException e) {
            if (trans.isActive()) trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public static int removeItems(String customerId, List<String> variantIds) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            Cart cart = findByCustomerId(em, customerId);
            int removed = 0;
            if (cart != null) {
                int before = cart.getCartItems().size();
                cart.getCartItems().removeIf(item -> variantIds.contains(item.getVariantId()));
                removed = before - cart.getCartItems().size();
            }
            trans.commit();
            return removed;
        } catch (RuntimeException e) {
            if (trans.isActive()) trans.rollback();
            throw e;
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
        if (result.isEmpty()) return null;
        return result.get(0);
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
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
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

    public static CartItem findForUpdate(EntityManager em, String cartId, String variantId) {
        CartItemId id = new CartItemId(cartId, variantId);
        return em.find(CartItem.class, id, LockModeType.PESSIMISTIC_WRITE);
    }
}
