package com.example.sportshop.model.cart;

public class CartItem {
    private int variant_id;
    int quantity;

    public CartItem() {
    }

    public CartItem(int variant_id, int quantity) {
        this.variant_id = variant_id;
        this.quantity = quantity;
    }

    public int getVariant_id() {
        return variant_id;
    }

    public void setVariant_id(int variant_id) {
        this.variant_id = variant_id;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}
