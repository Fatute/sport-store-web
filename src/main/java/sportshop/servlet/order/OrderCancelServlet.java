package sportshop.servlet.order;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import sportshop.service.admin.InventoryService;
import sportshop.service.order.OrderService;

import java.io.IOException;

@WebServlet("/orders/cancel")
public class OrderCancelServlet extends HttpServlet {

    private final OrderService orderService = new OrderService(new InventoryService());

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("customerId") == null) {
            response.sendRedirect(request.getContextPath() + "/login");

            return;
        }

        String token = (String) session.getAttribute("orderCsrf");
        if (token == null || !token.equals(request.getParameter("csrf"))) {
            response.sendError(403);
            return;
        }
        String customerId = (String) session.getAttribute("customerId");
        String orderId = request.getParameter("orderId");

        try {
            boolean confirmUnpaid = Boolean.parseBoolean(request.getParameter("confirmUnpaid"));
            orderService.cancel(customerId, orderId, confirmUnpaid);

            response.sendRedirect(request.getContextPath() + "/orders");
        } catch (IllegalArgumentException e) {
            response.sendError(400);
        } catch (SecurityException e) {
            response.sendError(403);
        } catch (IllegalStateException e) {
            request.setAttribute("error", e.getMessage());
            request.setAttribute("orders", orderService.listOrders(customerId, null, null, null));
            request.getRequestDispatcher("/pages/order.jsp").forward(request, response);
        }
    }
}
