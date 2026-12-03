package com.example.sportshop.model.product;

import java.io.Serializable;
import java.util.*;

public class ProductVariant implements Serializable {
    private String variantId;
    private String productId;
    private String sku;
    private String size;
    private String color;
    private double price;
    private List<ProductImage> productImages;

    public ProductVariant() {
        this.variantId = "";
        this.productId = "";
        this.sku = "";
        this.size = "";
        this.color = "";
        this.price = 0;
        this.productImages = new ArrayList<>();
    }

    public ProductVariant(String variantId, String productId, String sku, String size, String color, double price) {
        this.variantId = variantId;
        this.productId = productId;
        this.sku = sku;
        this.size = size;
        this.color = color;
        this.price = price;
        this.productImages = new ArrayList<>();
    }

    public ProductVariant(String variantId, String productId, String sku, String size, String color, double price, List<ProductImage> productImages) {
        this.variantId = variantId;
        this.productId = productId;
        this.sku = sku;
        this.size = size;
        this.color = color;
        this.price = price;
        this.productImages = (productImages != null) ? productImages : new ArrayList<>();
    }

    public String getVariantId() {
        return variantId;
    }

    public void setVariantId(String variantId) {
        this.variantId = variantId;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        this.size = size;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public List<ProductImage> getProductImages() {
        return productImages;
    }

    public void setProductImages(List<ProductImage> productImages) {
        this.productImages = (productImages != null) ? productImages : new ArrayList<>();
    }
}
