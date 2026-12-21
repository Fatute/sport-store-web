package sportshop.servlet.order;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import sportshop.dto.order.OrderDetailResponse;
import sportshop.service.admin.InventoryService;
import sportshop.service.order.OrderService;

import java.io.IOException;

@WebServlet("/order-complete")
public class OrderCompleteServlet extends HttpServlet {

    private final OrderService orderService = new OrderService(new InventoryService());

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("customerId") == null) {
            response.sendRedirect(request.getContextPath() + "/login");

            return;
        }

        String customerId = session.getAttribute("customerId").toString();
        String orderId = request.getParameter("orderId");

        try {
            OrderDetailResponse order = orderService.getOrderDetail(customerId, orderId);
            request.setAttribute("order", order);

            request.getRequestDispatcher("/pages/order-complete.jsp").forward(request, response);
        } catch (IllegalArgumentException e) {
            response.sendError(404);
        } catch (SecurityException e) {
            response.sendError(403);
        }
    }
}
