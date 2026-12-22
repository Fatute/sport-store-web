package sportshop.servlet.order;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import sportshop.service.admin.InventoryService;
import sportshop.service.order.OrderService;
import sportshop.service.order.VietQr;

import java.io.IOException;

@WebServlet("/payment-qr")
public class PaymentQrServlet extends HttpServlet {
    private final OrderService orders = new OrderService(new InventoryService());

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        response.setHeader("Cache-Control", "no-store");
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("customerId") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        try {
            var order = orders.getOrderDetail(session.getAttribute("customerId").toString(),
                    request.getParameter("orderId"));
            if (order.payment() == null || !VietQr.METHOD.equals(order.payment().paymentMethod())
                    || !"UNPAID".equals(order.payment().paymentStatus()) || !"PENDING".equals(order.status())) {
                response.sendRedirect(request.getContextPath() + "/order-detail?orderId=" + order.orderId());
                return;
            }
            request.setAttribute("order", order);
            if (VietQr.enabled()) {
                request.setAttribute("qrImage", VietQr.image(order.orderId(), order.total()));
                request.setAttribute("bank", VietQr.bank());
                request.setAttribute("account", VietQr.account());
                request.setAttribute("recipient", VietQr.name());
                request.setAttribute("reference", VietQr.reference(order.orderId()));
            }
            request.getRequestDispatcher("/WEB-INF/payment-qr.jsp").forward(request, response);
        } catch (IllegalArgumentException | SecurityException e) {
            response.sendError(404);
        }
    }
}
