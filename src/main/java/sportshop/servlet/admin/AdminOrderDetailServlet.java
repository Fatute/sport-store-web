package sportshop.servlet.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import sportshop.dto.order.OrderDetailResponse;
import sportshop.service.admin.InventoryService;
import sportshop.service.order.AdminOrderService;
import sportshop.service.order.VietQr;
import sportshop.service.order.OrderService;
import sportshop.service.order.PaymentService;

import java.io.IOException;
import java.util.UUID;

@WebServlet("/admin/order-detail")
public class AdminOrderDetailServlet extends HttpServlet {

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

        String orderId = request.getParameter("orderId");

        if (orderId == null || orderId.isEmpty()) {
            response.sendError(400);
            return;
        }

        try {
            OrderDetailResponse order = adminOrderService.detail(orderId);
            if (session.getAttribute("orderCsrf") == null) {
                session.setAttribute("orderCsrf", UUID.randomUUID().toString());
            }
            request.setAttribute("order", order);
            if (order.payment() != null && VietQr.METHOD.equals(order.payment().paymentMethod())) {
                request.setAttribute("transferReference", VietQr.reference(order.orderId()));
            }

            request.getRequestDispatcher("/pages/admin/order-detail.jsp").forward(request, response);
        } catch (IllegalArgumentException e) {
            response.sendError(404);
        }
    }
}
