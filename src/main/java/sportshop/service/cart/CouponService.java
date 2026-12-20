package sportshop.service.cart;

import jakarta.persistence.EntityManager;
import sportshop.dao.order.CouponDAO;
import sportshop.dto.cart.CouponRequest;
import sportshop.dto.cart.DiscountResponse;
import sportshop.model.order.Coupon;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Locale;

public class CouponService {
    private static final ZoneId VN_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    private final CartService cartService;

    public CouponService(CartService cartService) {
        this.cartService = cartService;
    }

    public DiscountResponse validate(String customerId, CouponRequest input) {
        if (customerId == null || customerId.isBlank()) {
            throw new IllegalArgumentException("Missing customerId");
        }
        BigDecimal subtotal = (input == null)
                ? BigDecimal.ZERO
                : cartService.calculateSelectedSubtotal(customerId, input.selectedVariantIds());
        String code = (input == null) ? null : input.couponCode();
        LocalDateTime now = LocalDateTime.now(VN_ZONE);
        return calculateDiscount(null, code, subtotal, now);
    }

    public DiscountResponse calculateDiscount(EntityManager em, String code, BigDecimal subtotal, LocalDateTime now) {
        BigDecimal safeSubtotal = (subtotal == null || subtotal.signum() < 0) ? BigDecimal.ZERO : subtotal;
        if (code == null || code.isBlank()) {
            return new DiscountResponse(null, null, BigDecimal.ZERO);
        }

        String normalized = code.trim().toUpperCase(Locale.ROOT);
        Coupon coupon = (em != null)
                ? CouponDAO.findByCode(em, normalized)
                : CouponDAO.findByCode(normalized);

        if (coupon == null) {
            throw new IllegalArgumentException("COUPON_NOT_FOUND");
        }

        LocalDateTime effectiveNow = (now != null) ? now : LocalDateTime.now(VN_ZONE);
        LocalDateTime createdAt = coupon.getCreatedAt();
        LocalDateTime expiredAt = coupon.getExpiredAt();

        if (createdAt != null && effectiveNow.isBefore(createdAt)) {
            throw new IllegalArgumentException("COUPON_NOT_STARTED");
        }
        if (expiredAt != null && !effectiveNow.isBefore(expiredAt)) { // expiredAt <= now
            throw new IllegalArgumentException("COUPON_EXPIRED");
        }

        BigDecimal discount;
        BigDecimal value = BigDecimal.valueOf(coupon.getDiscountValue());
        if ("PERCENT".equals(coupon.getDiscountType())) {
            discount = safeSubtotal
                    .multiply(value)
                    .divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP);
        } else if ("FIXED".equals(coupon.getDiscountType())) {
            discount = value.setScale(0, RoundingMode.HALF_UP);
        } else {
            throw new IllegalArgumentException("INVALID_COUPON_TYPE");
        }

        if (discount.compareTo(safeSubtotal) > 0) {
            discount = safeSubtotal;
        }
        if (discount.signum() < 0) {
            discount = BigDecimal.ZERO;
        }

        return new DiscountResponse(coupon.getCouponId(), coupon.getCode(), discount);
    }
}