package com.example.sportshop.model.product;

import java.io.Serializable;
import java.util.*;

public class Product implements Serializable {
    private String productId;
    private String productName;
    private String gender;
    private Double basePrice;
    private boolean active;

    private String categoryId;
    private String brandId;
    private Category category;
    private Brand brand;
    private List<ProductVariant> variants;

    public Product() {
        productId = "";
        productName = "";
        gender = "";
        basePrice = 0.0;
        active = false;
        categoryId = "";
        brandId = "";
        category = null;
        brand = null;
        variants = new ArrayList<>();
    }

    public Product(String productId, String productName, String gender, Double basePrice, boolean active) {
        this();
        this.productId = productId;
        this.productName = productName;
        this.gender = gender;
        this.basePrice = basePrice;
        this.active = active;
    }

    public Product(String productId, String productName, String gender, Double basePrice, boolean active, String categoryId, String brandId) {
        this(productId, productName, gender, basePrice, active);
        this.categoryId = categoryId;
        this.brandId = brandId;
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

    public Double getBasePrice() {
        return basePrice;
    }

    public void setBasePrice(Double basePrice) {
        this.basePrice = basePrice;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(String categoryId) {
        this.categoryId = categoryId;
    }

    public String getBrandId() {
        return brandId;
    }

    public void setBrandId(String brandId) {
        this.brandId = brandId;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public Brand getBrand() {
        return brand;
    }

    public void setBrand(Brand brand) {
        this.brand = brand;
    }

    public List<ProductVariant> getVariants() {
        return variants;
    }

    public void setVariants(List<ProductVariant> variants) {
        this.variants = (variants != null) ? variants : new ArrayList<>();
    }
}