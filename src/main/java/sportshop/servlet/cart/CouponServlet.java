package sportshop.servlet.cart;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import sportshop.dto.cart.CouponRequest;
import sportshop.dto.cart.DiscountResponse;
import sportshop.service.cart.CouponService;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/coupon")
public class CouponServlet extends HttpServlet {
    private final CouponService couponService = new CouponService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException,IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("customerId") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String customerId = (String)session.getAttribute("customerId");
        String couponCode = request.getParameter("couponCode");
        String[] variantIdParams = request.getParameterValues("selectedVariantIds");
        List<String> selectedVariantIds = new ArrayList<>();
        if (variantIdParams != null) {
            for (String id : variantIdParams) {
                selectedVariantIds.add(id);
            }
        }

        try {
            DiscountResponse discount = couponService.validate(
                    customerId,
                    new CouponRequest(couponCode, selectedVariantIds)
            );
            session.setAttribute("discount", discount);
            response.sendRedirect(request.getContextPath() + "/cart");
        } catch (IllegalArgumentException e) {
            response.sendError(400);
        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(500);
        }
    }
}