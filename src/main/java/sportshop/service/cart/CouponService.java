package sportshop.service.cart;

import sportshop.dao.order.CouponDAO;
import sportshop.dto.cart.CartItemResponse;
import sportshop.dto.cart.CartResponse;
import sportshop.dto.cart.CouponRequest;
import sportshop.dto.cart.DiscountResponse;
import sportshop.model.order.Coupon;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public class CouponService {
    private static final ZoneId VN_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    private final CartService cartService = new CartService();

    public DiscountResponse validate(String customerId, CouponRequest input) {
        if (customerId == null || customerId.isBlank()) {
            throw new IllegalArgumentException("Thiếu mã khách hàng");
        }

        BigDecimal subtotal = BigDecimal.ZERO;
        if (input != null && input.selectedVariantIds() != null && !input.selectedVariantIds().isEmpty()) {
            Set<String> selected = new HashSet<>(input.selectedVariantIds());
            CartResponse cart = cartService.getCart(customerId);
            for (CartItemResponse item : cart.items()) {
                if (selected.contains(item.variantId())) {
                    subtotal = subtotal.add(item.lineTotal());
                }
            }
        }

        String code = (input == null) ? null : input.couponCode();
        return calculateDiscount(code, subtotal, LocalDateTime.now(VN_ZONE));
    }

    public DiscountResponse calculateDiscount(String code, BigDecimal subtotal, LocalDateTime now) {
        Coupon coupon = findValidCoupon(code, now);
        if (coupon == null) {
            return new DiscountResponse(null, null, BigDecimal.ZERO);
        }
        BigDecimal discount = calculateDiscount(coupon, subtotal);
        return new DiscountResponse(coupon.getCouponId(), coupon.getCode(), discount);
    }

    public Coupon findValidCoupon(String code, LocalDateTime now) {
        if (code == null || code.isBlank()) {
            return null;
        }

        String normalized = code.trim().toUpperCase(Locale.ROOT);
        Coupon coupon = CouponDAO.findByCode(normalized);
        if (coupon == null) {
            throw new IllegalArgumentException("Mã giảm giá không tồn tại");
        }

        LocalDateTime effectiveNow = (now != null) ? now : LocalDateTime.now(VN_ZONE);
        if (coupon.getCreatedAt() != null && effectiveNow.isBefore(coupon.getCreatedAt())) {
            throw new IllegalArgumentException("Mã giảm giá chưa đến ngày áp dụng");
        }
        if (coupon.getExpiredAt() != null && !effectiveNow.isBefore(coupon.getExpiredAt())) {
            throw new IllegalArgumentException("Mã giảm giá đã hết hạn");
        }

        return coupon;
    }

    public BigDecimal calculateDiscount(Coupon coupon, BigDecimal subtotal) {
        if (coupon == null) {
            return BigDecimal.ZERO;
        }

        BigDecimal safeSubtotal = (subtotal == null || subtotal.signum() < 0) ? BigDecimal.ZERO : subtotal;
        validateDiscount(coupon);
        BigDecimal value = BigDecimal.valueOf(coupon.getDiscountValue());
        BigDecimal discount;
        if ("PERCENT".equalsIgnoreCase(coupon.getDiscountType())) {
            discount = safeSubtotal.multiply(value).divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP);
        } else {
            discount = value.setScale(0, RoundingMode.HALF_UP);
        }
        return discount.min(safeSubtotal);
    }

    public void create(Coupon coupon) {
        if (coupon == null) throw new IllegalArgumentException("Thiếu mã giảm giá");
        if (coupon.getCreatedAt() == null) coupon.setCreatedAt(LocalDateTime.now(VN_ZONE));
        validateCoupon(coupon);
        CouponDAO.insert(coupon);
    }

    public void update(Coupon coupon) {
        validateCoupon(coupon);
        CouponDAO.update(coupon);
    }

    private void validateCoupon(Coupon coupon) {
        if (coupon == null || coupon.getCode() == null || coupon.getCode().isBlank()) {
            throw new IllegalArgumentException("Thiếu mã giảm giá");
        }
        coupon.setCode(coupon.getCode().trim().toUpperCase(Locale.ROOT));
        validateDiscount(coupon);
        if (coupon.getCreatedAt() != null && coupon.getExpiredAt() != null
                && !coupon.getExpiredAt().isAfter(coupon.getCreatedAt())) {
            throw new IllegalArgumentException("Ngày hết hạn phải sau ngày bắt đầu");
        }
    }

    private void validateDiscount(Coupon coupon) {
        Double value = coupon.getDiscountValue();
        if (value == null || !Double.isFinite(value) || value <= 0) {
            throw new IllegalArgumentException("Giá trị giảm giá không hợp lệ");
        }
        if ("PERCENT".equalsIgnoreCase(coupon.getDiscountType())) {
            if (value > 100) throw new IllegalArgumentException("Phần trăm giảm giá không hợp lệ");
        } else if (!"FIXED".equalsIgnoreCase(coupon.getDiscountType())) {
            throw new IllegalArgumentException("Loại mã giảm giá không hợp lệ");
        }
    }
}
