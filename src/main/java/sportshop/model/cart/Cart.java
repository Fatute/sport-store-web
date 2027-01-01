package sportshop.model.cart;

import sportshop.model.customer.Customer;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.*;

@Entity
@Table(name = "carts")
public class Cart implements Serializable {
    @Id
    @Column(name = "cart_id", nullable = false)
    private String cartId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private Customer customer;

    @OneToMany(mappedBy = "cart", fetch = FetchType.LAZY,
            cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CartItem> cartItems;

    public Cart() {
        this.cartId = "";
        this.cartItems = new ArrayList<>();
    }

    public Cart(String cartId) {
        this.cartId = cartId;
        this.cartItems = new ArrayList<>();
    }

    public void addItem(CartItem cartItem) {
        cartItem.setCart(this);
        this.cartItems.add(cartItem);
    }

    public String getCartId() {
        return cartId;
    }

    public List<CartItem> getCartItems() {
        return cartItems;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }
}
