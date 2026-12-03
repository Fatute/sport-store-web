package com.example.sportshop.model.product;

import java.io.Serializable;

public class ProductImage implements Serializable {
    private String imageId;
    private String productId;
    private String variantId;
    private String imageUrl;
    private boolean thumbnail;

    public ProductImage() {
        imageId = "";
        productId = "";
        variantId = "";
        imageUrl = "";
        thumbnail = false;
    }

    public ProductImage(String imageId, String productId, String variantId, String imageUrl, boolean thumbnail) {
        this.imageId = imageId;
        this.productId = productId;
        this.variantId = variantId;
        this.imageUrl = imageUrl;
        this.thumbnail = thumbnail;
    }

    public String getImageId() {
        return imageId;
    }

    public void setImageId(String imageId) {
        this.imageId = imageId;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getVariantId() {
        return variantId;
    }

    public void setVariantId(String variantId) {
        this.variantId = variantId;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public boolean isThumbnail() {
        return thumbnail;
    }

    public void setThumbnail(boolean thumbnail) {
        this.thumbnail = thumbnail;
    }
}