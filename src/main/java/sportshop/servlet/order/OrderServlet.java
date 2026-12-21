package sportshop.servlet.order;

import jakarta.persistence.Id;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import sportshop.dto.order.OrderSummaryResponse;
import sportshop.service.admin.InventoryService;
import sportshop.service.order.CheckoutService;
import sportshop.service.order.OrderService;
import sportshop.service.order.PaymentService;

import java.io.IOException;
import java.util.List;

@WebServlet("/api/orders")
public class OrderServlet extends HttpServlet {

    private final InventoryService inventoryService = new InventoryService();
    private final OrderService orderService = new OrderService(inventoryService);

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("customerId") == null) {
            response.sendRedirect(request.getContextPath() + "/login");

            return;
        }

        String customerId = (String) session.getAttribute("customerId");

        List<OrderSummaryResponse> orders = orderService.listOrders(customerId);

        request.setAttribute("orders", orders);

        request.getRequestDispatcher("/pages/order.jsp").forward(request, response);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {

    }
}
