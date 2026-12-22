package sportshop.servlet.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import sportshop.dto.order.OrderDetailResponse;
import sportshop.dto.order.OrderStatusRequest;
import sportshop.dto.order.OrderSummaryResponse;
import sportshop.service.admin.InventoryService;
import sportshop.service.order.AdminOrderService;
import sportshop.service.order.OrderService;
import sportshop.service.order.PaymentService;

import java.io.IOException;
import java.util.List;

@WebServlet("/admin/orders")
public class AdminOrderServlet extends HttpServlet {

    private final InventoryService inventoryService = new InventoryService();
    private final OrderService orderService = new OrderService(inventoryService);
    private final PaymentService paymentService = new PaymentService();
    private final AdminOrderService adminOrderService = new AdminOrderService(orderService, paymentService);

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/login");

            return;
        }

        if (!"ADMIN".equals(session.getAttribute("role"))) {
            response.sendError(403);
            return;
        }

        String status = request.getParameter("status");
        List<OrderSummaryResponse> orders = adminOrderService.list(status);
        request.setAttribute("orders", orders);

        request.getRequestDispatcher("/pages/admin/orders.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/login");

            return;
        }

        if (!"ADMIN".equals(session.getAttribute("role"))) {
            response.sendError(403);

            return;
        }

        String adminId = (String) session.getAttribute("userId");
        String orderId = request.getParameter("orderId");
        String status = request.getParameter("status");
        boolean confirmCod = Boolean.parseBoolean(request.getParameter("confirmCod"));

        boolean confirmTransfer = Boolean.parseBoolean(request.getParameter("confirmTransfer"));
        OrderStatusRequest input = new OrderStatusRequest(orderId, status, confirmCod, confirmTransfer);

        try {

            adminOrderService.changeStatus(adminId, input);
            response.sendRedirect(request.getContextPath() + "/admin/orders");

        } catch (SecurityException e) {
            response.sendError(403);

        } catch (IllegalArgumentException e) {
            response.sendError(400);

        } catch (IllegalStateException e) {
            request.setAttribute("error", e.getMessage());
            OrderDetailResponse order = adminOrderService.detail(orderId);
            request.setAttribute("order", order);

            request.getRequestDispatcher("/pages/admin/order-detail.jsp").forward(request, response);
        }
    }
}
