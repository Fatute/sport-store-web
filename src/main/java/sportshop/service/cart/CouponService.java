package sportshop.service.cart;

import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import sportshop.dto.cart.CouponRequest;
import sportshop.dto.cart.DiscountResponse;

public class CouponService {

    public DiscountResponse validate(String customerId, CouponRequest input) {
        // TODO: Tính lại tiền từ các dòng giỏ đã chọn rồi gọi calculateDiscount.
        throw new UnsupportedOperationException("Chưa triển khai CouponService.validate");
    }

    public DiscountResponse calculateDiscount(EntityManager em, String code, BigDecimal subtotal, LocalDateTime now) {
        // TODO: Chuẩn hóa mã, kiểm tra hạn và giới hạn mức giảm theo tiền hàng. Không có mã thì giảm 0.
        throw new UnsupportedOperationException("Chưa triển khai CouponService.calculateDiscount");
    }
}
