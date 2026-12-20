package sportshop.service.cart;

import jakarta.persistence.EntityManager;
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
        return calculateDiscount(null, code, subtotal, LocalDateTime.now(VN_ZONE));
    }

    public DiscountResponse calculateDiscount(EntityManager em, String code, BigDecimal subtotal, LocalDateTime now) {
        BigDecimal safeSubtotal = (subtotal == null || subtotal.signum() < 0) ? BigDecimal.ZERO : subtotal;
        if (code == null || code.isBlank()) {
            return new DiscountResponse(null, null, BigDecimal.ZERO);
        }

        String normalized = code.trim().toUpperCase(Locale.ROOT);
        Coupon coupon = (em != null) ? CouponDAO.findByCode(em, normalized) : CouponDAO.findByCode(normalized);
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

        BigDecimal value = BigDecimal.valueOf(coupon.getDiscountValue());
        BigDecimal discount;
        if ("PERCENT".equalsIgnoreCase(coupon.getDiscountType())) {
            discount = safeSubtotal.multiply(value).divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP);
        } else if ("FIXED".equalsIgnoreCase(coupon.getDiscountType())) {
            discount = value.setScale(0, RoundingMode.HALF_UP);
        } else {
            throw new IllegalArgumentException("Loại mã giảm giá không hợp lệ");
        }

        if (discount.compareTo(safeSubtotal) > 0) {
            discount = safeSubtotal;
        }
        return new DiscountResponse(coupon.getCouponId(), coupon.getCode(), discount);
    }
}
