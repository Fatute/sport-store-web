package sportshop.model.order;

import jakarta.persistence.*;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;
import jakarta.persistence.*;

@Entity
@Table(name = "coupons")
public class Coupon implements Serializable {
    @Id
    @Column(name = "coupon_id", nullable = false)
    private String couponId;

    @Column(name = "code", nullable = false, unique = true)
    private String code;

    @Column(name = "discount_type", nullable = false)
    private String discountType;

    @Column(name = "discount_value", nullable = false)
    private Double discountValue;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "expired_at")
    private LocalDateTime expiredAt;

    @OneToMany(mappedBy = "coupon", fetch = FetchType.LAZY)
    private List<Order> orders = new ArrayList<>();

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
    public List<Order> getOrders() { return orders; }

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

    public void setOrders(List<Order> orders) { this.orders = orders; }
}
