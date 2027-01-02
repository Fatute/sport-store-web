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

import java.util.List;
import java.util.UUID;

public class CartDAO {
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

    public static Cart findByCustomerId(EntityManager em, String customerId) {
        if (em == null || customerId == null || customerId.isBlank()) return null;
        List<Cart> result = em.createQuery(
                        "SELECT c FROM Cart c WHERE c.customer.userId = :customerId", Cart.class)
                .setParameter("customerId", customerId)
                .getResultList();
        if (result.isEmpty()) return null;
        return result.get(0);
    }

    public static CartItem findForUpdate(EntityManager em, String cartId, String variantId) {
        CartItemId id = new CartItemId(cartId, variantId);
        return em.find(CartItem.class, id, LockModeType.PESSIMISTIC_WRITE);
    }
}
