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
import java.util.UUID;

@WebServlet("/order-detail")
public class OrderDetailServlet extends HttpServlet {

    private final OrderService orderService = new OrderService(new InventoryService());

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("customerId") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String customerId = (String) session.getAttribute("customerId");

        String orderId = request.getParameter("orderId");

        try {
            OrderDetailResponse order = orderService.getOrderDetail(customerId, orderId);
            if (session.getAttribute("orderCsrf") == null) {
                session.setAttribute("orderCsrf", UUID.randomUUID().toString());
            }
            request.setAttribute("order", order);
            request.getRequestDispatcher("/pages/order-detail.jsp").forward(request, response);
        } catch (IllegalArgumentException e) {
            response.sendError(400);
        } catch (SecurityException e) {
            response.sendError(403);
        }
    }

}
