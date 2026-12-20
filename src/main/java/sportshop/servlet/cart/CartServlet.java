package sportshop.servlet.cart;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import sportshop.dto.cart.CartItemRequest;
import sportshop.dto.cart.CartResponse;
import sportshop.service.cart.CartService;

import java.io.IOException;

@WebServlet("/api/cart")
public class CartServlet extends HttpServlet {
    private final CartService cartService = new CartService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String customerId = getCustomerId(req);
        if (customerId == null) {
            writeError(resp, 401, "UNAUTHORIZED", "Chưa đăng nhập");
            return;
        }
        CartResponse data = cartService.getCart(customerId);
        writeJson(resp, 200, data);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String customerId = getCustomerId(req);
        if (customerId == null) {
            writeError(resp, 401, "UNAUTHORIZED", "Chưa đăng nhập");
            return;
        }
        try {
            CartItemRequest body = readJson(req, CartItemRequest.class);
            CartResponse data = cartService.addToCart(customerId, body.variantId(), body.quantity());
            writeJson(resp, 200, data);
        } catch (CartService.OutOfStockException e) {
            writeError(resp, 409, "OUT_OF_STOCK", e.getMessage());
        } catch (CartService.NotFoundException e) {
            writeError(resp, 404, "NOT_FOUND", e.getMessage());
        } catch (IllegalArgumentException e) {
            writeError(resp, 400, "BAD_REQUEST", e.getMessage());
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String customerId = getCustomerId(req);
        if (customerId == null) {
            writeError(resp, 401, "UNAUTHORIZED", "Chưa đăng nhập");
            return;
        }
        try {
            CartItemRequest body = readJson(req, CartItemRequest.class);
            CartResponse data = cartService.updateQuantity(customerId, body.variantId(), body.quantity());
            writeJson(resp, 200, data);
        } catch (CartService.OutOfStockException e) {
            writeError(resp, 409, "OUT_OF_STOCK", e.getMessage());
        } catch (CartService.NotFoundException e) {
            writeError(resp, 404, "NOT_FOUND", e.getMessage());
        } catch (IllegalArgumentException e) {
            writeError(resp, 400, "BAD_REQUEST", e.getMessage());
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String customerId = getCustomerId(req);
        if (customerId == null) {
            writeError(resp, 401, "UNAUTHORIZED", "Chưa đăng nhập");
            return;
        }
        try {
            String variantId = req.getParameter("variantId");
            CartResponse data = cartService.removeFromCart(customerId, variantId);
            writeJson(resp, 200, data);
        } catch (IllegalArgumentException e) {
            writeError(resp, 400, "BAD_REQUEST", e.getMessage());
        }
    }

    private String getCustomerId(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return (session == null) ? null : (String) session.getAttribute("customerId");
    }

    private <T> T readJson(HttpServletRequest req, Class<T> clazz) throws IOException {
        // TODO: dùng JsonUtil của TV01 (Gson) để parse req.getReader()
        throw new UnsupportedOperationException("Chưa gắn JsonUtil");
    }

    private void writeJson(HttpServletResponse resp, int status, Object data) throws IOException {
        resp.setStatus(status);
        resp.setContentType("application/json;charset=UTF-8");
        // TODO: dùng JsonUtil.toJson(data) ghi ra resp.getWriter()
    }

    private void writeError(HttpServletResponse resp, int status, String code, String message) throws IOException {
        // TODO: trả ErrorResponse(code, message) của TV01
        writeJson(resp, status, java.util.Map.of("code", code, "message", message));
    }
}