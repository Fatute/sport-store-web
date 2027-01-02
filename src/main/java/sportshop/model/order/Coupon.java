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

    public String getCouponId() { return this.couponId; }
    public String getCode() { return this.code; }
    public String getDiscountType() { return this.discountType; }
    public Double getDiscountValue() { return this.discountValue; }
    public LocalDateTime getCreatedAt() { return this.createdAt; }
    public LocalDateTime getExpiredAt() { return this.expiredAt; }
}
