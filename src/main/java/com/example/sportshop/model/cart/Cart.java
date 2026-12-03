package com.example.sportshop.model.cart;

import java.io.Serializable;
import java.util.ArrayList;

public class Cart implements Serializable {
    private String cartId;
    private ArrayList<CartItem> cartItems;

    public Cart() {
        this.cartId = "";
        this.cartItems = null;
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

    public ArrayList<CartItem> getCartItems() {
        return cartItems;
    }

}