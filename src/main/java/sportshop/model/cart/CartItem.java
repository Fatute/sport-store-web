package sportshop.model.cart;

import java.io.Serializable;
import jakarta.persistence.*;

import sportshop.model.product.ProductVariant;

@Entity
@Table(name = "cart_items")
public class CartItem implements Serializable {
    @EmbeddedId
    private CartItemId id = new CartItemId();

    @MapsId("cartId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cart_id", nullable = false)
    private Cart cart;

    @MapsId("variantId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "variant_id", nullable = false)
    private ProductVariant variant;

    @Column(name = "quantity", nullable = false)
    private int quantity;

    public CartItem() {}

    public CartItem(String variantId, int quantity) {
        setVariantId(variantId);
        this.quantity = quantity;
    }

    public String getVariantId() {
        return id.getVariantId();
    }

    public void setVariantId(String variantId) {
        ProductVariant reference = new ProductVariant();
        reference.setVariantId(variantId);
        setVariant(reference);
    }

    public CartItemId getId() { return id; }
    public Cart getCart() { return cart; }
    public ProductVariant getVariant() { return variant; }

    public void setCart(Cart cart) {
        this.cart = cart;
        id = new CartItemId(cart.getCartId(), id.getVariantId());
    }

    public void setVariant(ProductVariant variant) {
        this.variant = variant;
        id = new CartItemId(id.getCartId(), variant.getVariantId());
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

}
