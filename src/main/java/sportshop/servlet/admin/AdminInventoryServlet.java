package sportshop.servlet.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import sportshop.dto.admin.StockAdjustmentRequest;
import sportshop.service.admin.InventoryService;

import java.io.IOException;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.UUID;

@WebServlet("/admin/inventory")
public class AdminInventoryServlet extends HttpServlet {
    private final InventoryService inventoryService = new InventoryService();

    private String getAdminId(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false); //ko co thi tra ve null
        if (session == null || !(session.getAttribute("userId") instanceof String id) || id.isBlank()) {
            // Chưa đăng nhập hoặc hết phiên thì chuyển về trang đăng nhập.
            resp.sendRedirect(req.getContextPath() + "/login");
            return null;
        }
        if (!"ADMIN".equals(session.getAttribute("role"))) {
            // Đã đăng nhập nhưng không có quyền quản trị (403).
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return null;
        }
        return id;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (getAdminId(req, resp) == null) return;
        HttpSession session = req.getSession(false);
        if (session.getAttribute("inventoryToken") == null) {
            session.setAttribute("inventoryToken", UUID.randomUUID().toString());
        }
        // Chỉ hiển thị thông báo thành công một lần sau khi chuyển trang.
        req.setAttribute("success", session.getAttribute("inventorySuccess"));
        session.removeAttribute("inventorySuccess");
        showPage(req, resp);
    }

    private void showPage(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Ho_Chi_Minh"));
        LocalDate from = today.withDayOfMonth(1);
        LocalDate to = today;
        try {
            if (req.getParameter("from") != null) from = LocalDate.parse(req.getParameter("from"));
            if (req.getParameter("to") != null) to = LocalDate.parse(req.getParameter("to"));
            if (from.isAfter(to) || from.getYear() < 1 || to.getYear() > 9999) {
                throw new DateTimeException("Khoảng ngày không hợp lệ");
            }
        } catch (DateTimeException e) {
            // Ngày sai định dạng hoặc sai khoảng thì dùng lại kỳ mặc định.
            resp.setStatus(400);
            req.setAttribute("error", "Khoảng ngày không hợp lệ. Đang hiển thị tháng hiện tại.");
            from = today.withDayOfMonth(1);
            to = today;
        }
        InventoryService.InventoryReport report = inventoryService.getInventoryReport(
                from, to, req.getParameter("keyword"),
                req.getParameter("status"));
        req.setAttribute("from", from);
        req.setAttribute("to", to);
        req.setAttribute("report", report);
        req.setAttribute("stocks", report.stocks());
        req.setAttribute("logs", inventoryService.listLogs(null, null, 1, 20));
        // Forward giữ nguyên request để JSP đọc các thuộc tính vừa gán.
        req.getRequestDispatcher("/pages/admin/inventory.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String adminId = getAdminId(req, resp);
        if (adminId == null) return;
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession(false);
        String token = (String) session.getAttribute("inventoryToken");
        // Từ chối phiếu nếu token CSRF không khớp với phiên hiện tại.
        if (token == null || !token.equals(req.getParameter("csrf"))) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        try {
            StockAdjustmentRequest input = new StockAdjustmentRequest(
                    req.getParameter("variantId"), req.getParameter("action"),
                    Integer.parseInt(req.getParameter("quantity")), req.getParameter("note"));
            inventoryService.adjustStock(adminId, input);
        } catch (IllegalArgumentException e) {
            // Dữ liệu phiếu không hợp lệ, kể cả khi số lượng không phải số nguyên.
            resp.setStatus(400);
            req.setAttribute("error", "Kiểm tra sản phẩm, loại phiếu và số lượng.");
            showPage(req, resp);
            return;
        } catch (InventoryService.StockException e) {
            // 409 khi xuất vượt tồn, 404 khi không tìm thấy biến thể hoặc admin.
            resp.setStatus(e.outOfStock() ? 409 : 404);
            req.setAttribute("error", e.getMessage());
            showPage(req, resp);
            return;
        }
        session.setAttribute("inventorySuccess", "Đã ghi phiếu và cập nhật tồn kho.");
        // Chuyển sang GET để F5 không gửi lại phiếu vừa lưu.
        resp.sendRedirect(req.getContextPath() + "/admin/inventory");
    }
}
