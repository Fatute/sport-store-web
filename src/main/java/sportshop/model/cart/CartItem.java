package sportshop.model.cart;

import java.io.Serializable;

public class CartItem implements Serializable {
    private String cartId;
    private String variantId;
    private int quantity;

    public CartItem() {
        this.variantId = "";
        this.quantity = 0;
    }

    public CartItem(String variantId, int quantity) {
        this.variantId = variantId;
        this.quantity = quantity;
    }

    public String getVariantId() {
        return variantId;
    }

    public void setVariantId(String variantId) {
        this.variantId = variantId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getCartId() {
        return cartId;
    }

    public void setCartId(String cartId) {
        this.cartId = cartId;
    }
}
