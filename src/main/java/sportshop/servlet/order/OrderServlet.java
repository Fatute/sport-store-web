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
import java.time.format.DateTimeParseException;

@WebServlet("/orders")
public class OrderServlet extends HttpServlet {

    private final InventoryService inventoryService = new InventoryService();
    private final OrderService orderService = new OrderService(inventoryService);

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("customerId") == null) {
            response.sendRedirect(request.getContextPath() + "/login");

            return;
        }

        String customerId = (String) session.getAttribute("customerId");
        try {
            request.setAttribute("orders", orderService.listOrders(customerId, request.getParameter("keyword"),
                    request.getParameter("status"), request.getParameter("month")));
        } catch (DateTimeParseException e) {
            response.setStatus(400);
            request.setAttribute("error", "Tháng đặt hàng không hợp lệ.");
        }

        request.getRequestDispatcher("/pages/order.jsp").forward(request, response);
    }
}
