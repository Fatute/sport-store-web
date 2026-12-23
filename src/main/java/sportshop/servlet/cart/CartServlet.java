package sportshop.servlet.cart;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import sportshop.dto.cart.CartResponse;
import sportshop.service.cart.CartService;

import java.io.IOException;

@WebServlet("/cart")
public class CartServlet extends HttpServlet {
    private final CartService cartService= new CartService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("customerId") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String error = (String) session.getAttribute("cartError");

        if (error != null) {
            request.setAttribute("error", error);
            session.removeAttribute("cartError");
        }

        String customerId = (String)session.getAttribute("customerId");
        CartResponse cart = cartService.getCart(customerId);
        request.setAttribute("cart", cart);
        request.getRequestDispatcher("/pages/cart.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("customerId") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String customerId = (String)session.getAttribute("customerId");
        String action = request.getParameter("action");
        String variantId = request.getParameter("variantId");

        try {
            if (action.equals("add")) {
                int quantity = Integer.parseInt((request.getParameter("quantity")));
                cartService.addToCart(customerId, variantId, quantity);
            } else if (action.equals("update")) {
                int quantity = Integer.parseInt((request.getParameter("quantity")));
                cartService.updateQuantity(customerId, variantId, quantity);
            } else if (action.equals("remove")) {
                cartService.removeFromCart(customerId, variantId);
            }
            response.sendRedirect(request.getContextPath() + "/cart");

        } catch (CartService.OutOfStockException e) {
            response.sendError(409);
        } catch (CartService.NotFoundException e) {
            response.sendError(404);
        } catch (SecurityException e) {
            response.sendError(403);
        } catch (IllegalArgumentException e) {
            response.sendError(400);
        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(500);
        }
    }
}