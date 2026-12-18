package sportshop.model.cart;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class CartItemId implements Serializable {
    @Column(name = "cart_id", nullable = false)
    private String cartId;

    @Column(name = "variant_id", nullable = false)
    private String variantId;

    public CartItemId() {}

    public CartItemId(String cartId, String variantId) {
        this.cartId = cartId;
        this.variantId = variantId;
    }

    public String getCartId() { return cartId; }
    public String getVariantId() { return variantId; }

    @Override
    public boolean equals(Object other) {
        return other instanceof CartItemId key
                && Objects.equals(cartId, key.cartId)
                && Objects.equals(variantId, key.variantId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(cartId, variantId);
    }
}
