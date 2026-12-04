package com.example.sportshop.model.order;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Coupon implements Serializable {
    private String couponId;
    private String code;
    private String discountType;
    private Double discountValue;
    private LocalDateTime createdAt;
    private LocalDateTime expiredAt;

    public Coupon() {
        this.couponId = "";
        this.code = "";
        this.discountType = "";
        this.discountValue = 0.0;
        this.createdAt = null;
        this.expiredAt = null;
    }

    public Coupon(String couponId, String code, String discountType,
                  Double discountValue, LocalDateTime createdAt, LocalDateTime expiredAt) {
        this.couponId = couponId;
        this.code = code;
        this.discountType = discountType;
        this.discountValue = discountValue;
        this.createdAt = createdAt;
        this.expiredAt = expiredAt;
    }

    public String getCouponId() { return this.couponId; }
    public String getCode() { return this.code; }
    public String getDiscountType() { return this.discountType; }
    public Double getDiscountValue() { return this.discountValue; }
    public LocalDateTime getCreatedAt() { return this.createdAt; }
    public LocalDateTime getExpiredAt() { return this.expiredAt; }

    public void setCouponId(String couponId) {
        this.couponId = couponId;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public void setDiscountType(String discountType) {
        this.discountType = discountType;
    }

    public void setDiscountValue(Double discountValue) {
        this.discountValue = discountValue;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void setExpiredAt(LocalDateTime expiredAt) {
        this.expiredAt = expiredAt;
    }
}