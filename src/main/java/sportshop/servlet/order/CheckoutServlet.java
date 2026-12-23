package sportshop.servlet.order;

import sportshop.service.order.VietQr;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import sportshop.dto.order.CheckoutRequest;
import sportshop.dto.order.CheckoutResponse;
import sportshop.service.admin.InventoryService;
import sportshop.service.cart.CartService;
import sportshop.service.customer.AddressService;
import sportshop.service.order.CheckoutService;
import sportshop.service.order.OrderService;
import sportshop.service.order.PaymentService;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@WebServlet("/checkout")
public class CheckoutServlet extends HttpServlet {

    private final InventoryService inventoryService = new InventoryService();
    private final PaymentService paymentService = new PaymentService();
    private final CheckoutService checkoutService = new CheckoutService(paymentService, inventoryService);
    private final CartService cartService = new CartService();
    private final AddressService addressService = new AddressService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("customerId") == null) {
            response.sendRedirect(request.getContextPath() + "/login");

            return;
        }

        String customerId = (String) session.getAttribute("customerId");
        String action =  request.getParameter("action");

        CheckoutRequest input = getCheckoutRequest(request);

        try {
            if ("preview".equals(action)) {
                CheckoutResponse preview = checkoutService.preview(customerId, input);
                request.setAttribute("preview", preview);
                showCheckout(request, response, customerId);
            } else if ("placeOrder".equals(action)) {
                CheckoutResponse result = checkoutService.placeOrder(customerId, input);

                String page = VietQr.METHOD.equals(input.paymentMethod()) ? "/payment-qr" : "/order-complete";
                response.sendRedirect(request.getContextPath() + page + "?orderId=" + result.orderId());
            } else {
                response.sendError(400);
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            request.setAttribute("error", e.getMessage());
            showCheckout(request, response, customerId);
        } catch (SecurityException e) {
            response.sendError(403);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("customerId") == null) {
            response.sendRedirect(request.getContextPath() + "/login");

            return;
        }
        String customerId = session.getAttribute("customerId").toString();

        String from = request.getParameter("from");
        String[] Ids = request.getParameterValues("selectedVariantIds");

        if ("cart".equals(from) && Ids == null) {
            session.setAttribute("cartError", "Vui lòng chọn ít nhất một sản phẩm để thanh toán.");

            response.sendRedirect(request.getContextPath() + "/cart");

            return;
        }

        showCheckout(request, response, customerId);
    }

    private void showCheckout(HttpServletRequest request,
                              HttpServletResponse response,
                              String customerId)
            throws IOException, ServletException {

        String[] ids = request.getParameterValues("selectedVariantIds");

        String note = request.getParameter("note");
        String coupon = request.getParameter("couponCode");
        String payment = request.getParameter("paymentMethod");

        // Lấy lại thông tin sau khi thêm địa chỉ
        if ("1".equals(request.getParameter("resume"))) {

            HttpSession session = request.getSession(false);

            if (session != null) {
                ids = (String[]) session.getAttribute("draftItems");
                note = (String) session.getAttribute("draftNote");
                coupon = (String) session.getAttribute("draftCoupon");
                payment = (String) session.getAttribute("draftPayment");
            }
        }

        List<String> selectedIds =
                ids == null ? List.of() : Arrays.asList(ids);

        request.setAttribute("selectedIds", selectedIds);
        request.setAttribute("checkoutNote", note);
        request.setAttribute("checkoutCoupon", coupon);
        request.setAttribute("checkoutPayment", payment);

        request.setAttribute("qrEnabled", VietQr.enabled());
        request.setAttribute("cart", cartService.getCart(customerId));
        request.setAttribute("addresses", addressService.list(customerId));

        request.getRequestDispatcher("/pages/checkout.jsp")
                .forward(request, response);
    }

    private CheckoutRequest getCheckoutRequest(HttpServletRequest request) {
        String addressId = request.getParameter("addressId");
        String[] ids = request.getParameterValues("selectedVariantIds");
        List<String> selectedVariantIds = new ArrayList<>();
        if (ids == null) {
            selectedVariantIds = List.of();
        } else {
            selectedVariantIds = Arrays.asList(ids);
        }

        String paymentMethod = request.getParameter("paymentMethod");
        String couponCode =  request.getParameter("couponCode");
        String note = request.getParameter("note");

        if (note == null) {
            note = "";
        }

        return new CheckoutRequest(addressId, selectedVariantIds, paymentMethod, couponCode, note);
    }
}
