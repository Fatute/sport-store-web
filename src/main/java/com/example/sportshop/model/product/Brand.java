package com.example.sportshop.model.product;

public class Brand {
    private String brandId;
    private String brandName;
    private String logoUrl;

    public Brand() {
    }

    public Brand(String brandId, String brandName, String logoUrl) {
        this.brandId = brandId;
        this.brandName = brandName;
        this.logoUrl = logoUrl;
    }

    public String getBrandId() {
        return brandId;
    }

    public void setBrandId(String brandId) {
        this.brandId = brandId;
    }

    public String getBrandName() {
        return brandName;
    }

    public void setBrandName(String brandName) {
        this.brandName = brandName;
    }

    public String getLogoUrl() {
        return logoUrl;
    }

    public void setLogoUrl(String logoUrl) {
        this.logoUrl = logoUrl;
    }
}