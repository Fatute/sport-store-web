package com.example.sportshop.model.product;

import java.io.Serializable;

public class Product implements Serializable {
    private String productId;
    private String productName;
    private String gender;
    private double basePrice;
    private boolean active;

    public Product() {
        this.productId = "";
        this.productName = "";
        this.gender = "";
        this.basePrice = 0;
        this.active = false;
    }

    public Product(String productId, String productName, String gender, double basePrice, boolean active) {
        this.productId = productId;
        this.productName = productName;
        this.gender = gender;
        this.basePrice = basePrice;
        this.active = active;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public double getBasePrice() {
        return basePrice;
    }

    public void setBasePrice(double basePrice) {
        this.basePrice = basePrice;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
