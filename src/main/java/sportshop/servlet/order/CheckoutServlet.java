package sportshop.servlet.order;

import jakarta.persistence.PersistenceException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import sportshop.dto.auth.AddressResponse;
import sportshop.dto.cart.CartResponse;
import sportshop.dto.order.CheckoutRequest;
import sportshop.dto.order.CheckoutResponse;
import sportshop.dto.order.Draft;
import sportshop.service.admin.InventoryService;
import sportshop.service.cart.CartService;
import sportshop.service.customer.AddressService;
import sportshop.service.order.CheckoutService;
import sportshop.service.order.PaymentService;
import sportshop.service.order.VietQr;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@WebServlet("/checkout")
public class CheckoutServlet extends HttpServlet {

    private final CheckoutService checkoutService = new CheckoutService(new PaymentService(), new InventoryService());
    private final CartService cartService = new CartService();
    private final AddressService addressService = new AddressService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("customerId") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String customerId = (String) session.getAttribute("customerId");
        CartResponse cart = cartService.getCart(customerId);
        CheckoutRequest input = getCheckoutRequest(request);
        List<AddressResponse> addresses = addressService.list(customerId);
        Draft draft;
        synchronized (session) {
            draft = (Draft) session.getAttribute("checkoutDraft");
            session.removeAttribute("checkoutDraft");
            session.removeAttribute("checkoutPreview");
        }

        try {
            if ("1".equals(request.getParameter("resume"))) {
                // Quay về từ sổ địa chỉ, chỉ khôi phục khi vẫn đúng khách và số lượng.
                if (draft == null || !draft.equals(snapshot(customerId, draft.input(), cart))) {
                    throw new IllegalArgumentException("Giỏ hàng đã thay đổi. Vui lòng chọn lại.");
                }
                CheckoutRequest old = draft.input();
                // Nếu khách quay lại mà chưa lưu địa chỉ mới, giữ lựa chọn ban đầu.
                String addressId = input.addressId() == null ? old.addressId() : input.addressId();
                if (addressId != null && addresses.stream().noneMatch(a -> a.addressId().equals(addressId))) {
                    throw new IllegalArgumentException("Địa chỉ không hợp lệ. Vui lòng chọn lại.");
                }
                input = new CheckoutRequest(addressId, old.selectedVariantIds(),
                        old.paymentMethod(), old.couponCode(), old.note());
            } else if ("cart".equals(request.getParameter("from")) || !input.selectedVariantIds().isEmpty()) {
                snapshot(customerId, input, cart);
            }
        } catch (IllegalArgumentException e) {
            session.setAttribute("cartError", e.getMessage());
            response.sendRedirect(request.getContextPath() + "/cart");
            return;
        }
        showCheckout(request, response, addresses, cart, input);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("customerId") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String action = request.getParameter("action");
        Draft saved;
        CheckoutResponse preview;
        synchronized (session) {
            String token = (String) session.getAttribute("checkoutCsrf");
            if (token == null || !token.equals(request.getParameter("csrf"))) {
                response.sendError(403, "Form đã hết hiệu lực. Vui lòng mở lại trang thanh toán.");
                return;
            }
            // Tính lại có thể gửi nhiều lần. Chỉ dùng mã một lần khi đặt hàng.
            if ("placeOrder".equals(action)) {
                session.removeAttribute("checkoutCsrf");
            }
            saved = (Draft) session.getAttribute("checkoutDraft");
            preview = (CheckoutResponse) session.getAttribute("checkoutPreview");
            session.removeAttribute("checkoutDraft");
            session.removeAttribute("checkoutPreview");
        }

        String customerId = (String) session.getAttribute("customerId");
        CheckoutRequest input = getCheckoutRequest(request);
        CartResponse cart = cartService.getCart(customerId);

        try {
            Draft current = snapshot(customerId, input, cart);
            if ("addAddress".equals(action)) {
                session.setAttribute("checkoutDraft", current);
                response.sendRedirect(request.getContextPath() + "/addresses?from=checkout");
                return;
            }

            if ("preview".equals(action)) {
                preview = checkoutService.preview(customerId, input);
                synchronized (session) {
                    session.setAttribute("checkoutDraft", current);
                    session.setAttribute("checkoutPreview", preview);
                }
                request.setAttribute("preview", preview);
            } else if ("placeOrder".equals(action)) {
                if (!current.equals(saved)) {
                    throw new IllegalStateException("Vui lòng tính lại trước khi đặt hàng.");
                }
                CheckoutResponse result = checkoutService.placeOrder(customerId, input, preview);
                String page = VietQr.METHOD.equals(input.paymentMethod()) ? "/payment-qr" : "/order-complete";
                response.sendRedirect(request.getContextPath() + page + "?orderId=" + result.orderId());
                return;
            } else {
                response.sendError(400);
                return;
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            request.setAttribute("error", e.getMessage());
            cart = cartService.getCart(customerId);
        } catch (SecurityException e) {
            response.sendError(403);
            return;
        } catch (PersistenceException e) {
            log("Lỗi database khi thanh toán", e);

            response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);

            boolean placingOrder = "placeOrder".equals(action);

            String message = placingOrder
                    ? "Chưa xác nhận được kết quả đặt hàng. "
                    + "Vui lòng kiểm tra lịch sử đơn hàng trước khi đặt lại."
                    : "Không thể tải thông tin thanh toán. "
                    + "Vui lòng thử lại sau.";

            request.setAttribute("dataMessage", message);
            request.setAttribute("placingOrder", placingOrder);

            request.getRequestDispatcher("/WEB-INF/checkout-error.jsp")
                    .forward(request, response);
            return;
        }
        showCheckout(request, response, addressService.list(customerId), cart, input);
    }

    private void showCheckout(HttpServletRequest req, HttpServletResponse resp,
                              List<AddressResponse> addresses, CartResponse cart, CheckoutRequest input)
            throws ServletException, IOException {
        HttpSession session = req.getSession();
        synchronized (session) {
            if (session.getAttribute("checkoutCsrf") == null) {
                session.setAttribute("checkoutCsrf", UUID.randomUUID().toString());
            }
        }
        resp.setHeader("Cache-Control", "no-store");
        req.setAttribute("cart", cart);
        req.setAttribute("addresses", addresses);
        req.setAttribute("input", input);
        req.setAttribute("qrEnabled", VietQr.enabled());
        req.getRequestDispatcher("/pages/checkout.jsp").forward(req, resp);
    }

    private CheckoutRequest getCheckoutRequest(HttpServletRequest request) {
        String[] ids = request.getParameterValues("selectedVariantIds");
        String method = request.getParameter("paymentMethod");
        String note = request.getParameter("note");
        return new CheckoutRequest(request.getParameter("addressId"),
                ids == null ? List.of() : List.of(ids),
                method == null ? "COD" : method,
                request.getParameter("couponCode"), note == null ? "" : note);
    }

    private Draft snapshot(String customerId, CheckoutRequest input, CartResponse cart) {
        List<String> ids = input.selectedVariantIds();
        if (ids.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng chọn ít nhất một sản phẩm.");
        }

        Map<String, Integer> quantities = new HashMap<>();
        for (var item : cart.items()) {
            if (ids.contains(item.variantId())) {
                quantities.put(item.variantId(), item.quantity());
            }
        }
        if (quantities.size() != ids.size()) {
            throw new IllegalArgumentException("Lựa chọn không khớp với giỏ hàng.");
        }

        return new Draft(customerId, input, Map.copyOf(quantities));
    }
}
