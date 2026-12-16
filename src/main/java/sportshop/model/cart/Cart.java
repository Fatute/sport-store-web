package sportshop.model.cart;

import sportshop.model.customer.Customer;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.*;

@Entity
@Table(name = "Cart")
public class Cart implements Serializable {
    @Id
    @Column(name = "cart_id", nullable = false)
    private String cartId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private Customer customer;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "cart_items", joinColumns = @JoinColumn(name = "cart_id"))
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

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public void setCartItems(List<CartItem> cartItems) {
        this.cartItems = cartItems == null ? new ArrayList<>() : cartItems;
    }
}