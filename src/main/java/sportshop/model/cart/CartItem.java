package sportshop.model.cart;

import java.io.Serializable;
import jakarta.persistence.*;

@Embeddable
public class CartItem implements Serializable {
    @Column(name = "variant_id", nullable = false)
    private String variantId;

    @Column(name = "quantity", nullable = false)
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

}
