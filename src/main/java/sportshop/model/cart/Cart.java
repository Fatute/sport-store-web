package sportshop.model.cart;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Cart implements Serializable {
    private String customerId;
    private String cartId;
    private List<CartItem> cartItems;

    public Cart() {
        this.cartId = "";
        this.cartItems = new ArrayList<>();
    }

    public Cart(String cartId) {
        this.cartId = cartId;
        this.cartItems = new ArrayList<>();
    }

    public void addItem (CartItem cartItem) {
        this.cartItems.add(cartItem);
    }

    public String getCartId() {
        return cartId;
    }

    public void setCartId(String cartId) {
        this.cartId = cartId;
    }

    public List<CartItem> getCartItems() {
        return cartItems;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public void setCartItems(List<CartItem> cartItems) {
        this.cartItems = cartItems == null ? new ArrayList<>() : cartItems;
    }
}
