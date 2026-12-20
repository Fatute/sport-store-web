package sportshop.servlet.cart;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import sportshop.dto.cart.CouponRequest;
import sportshop.dto.cart.DiscountResponse;
import sportshop.service.cart.CartService;
import sportshop.service.cart.CouponService;

import java.io.IOException;

@WebServlet("/api/coupons/validate")
public class CouponServlet extends HttpServlet {
    private final CouponService couponService = new CouponService(new CartService());

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        String customerId = (session == null) ? null : (String) session.getAttribute("customerId");
        if (customerId == null) {
            resp.setStatus(401);
            return;
        }
        try {
            CouponRequest body = null; // TODO: parse JSON bằng JsonUtil
            DiscountResponse data = couponService.validate(customerId, body);
            resp.setStatus(200);
            resp.setContentType("application/json;charset=UTF-8");
            // TODO: ghi JSON data
        } catch (IllegalArgumentException e) {
            resp.setStatus(400);
            // TODO: ghi ErrorResponse(e.getMessage(), ...)
        }
    }
}