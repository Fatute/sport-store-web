package sportshop.servlet.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import sportshop.dto.admin.RevenueQuery;
import sportshop.dto.admin.RevenueResponse;
import sportshop.dto.admin.SalesGroupResponse;
import sportshop.service.admin.StatisticsService;

import java.io.IOException;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

@WebServlet("/admin/revenue")
public class AdminRevenueServlet extends HttpServlet {
    private final StatisticsService statisticsService = new StatisticsService();
    private static final int DEFAULT_LIMIT = 5; // Số sản phẩm bán chạy cần hiển thị.
    private static final ZoneId VN_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    private String getAdminId(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        HttpSession session = req.getSession(false);
        if (session == null || !(session.getAttribute("userId") instanceof String id) || id.isBlank()) {
            // Chưa đăng nhập hoặc hết phiên thì chuyển về trang đăng nhập.
            resp.sendRedirect(req.getContextPath() + "/login");
            return null;
        }
        if (!"ADMIN".equals(session.getAttribute("role"))) {
            // Đã đăng nhập nhưng không có quyền quản trị.
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return null;
        }

        return id;
    }

    private RevenueQuery readRevenueQuery(HttpServletRequest req) {
        String fromParam = req.getParameter("from");
        String toParam = req.getParameter("to");
        LocalDate today = LocalDate.now(VN_ZONE);

        // Mặc định thống kê từ đầu tháng đến hôm nay.
        LocalDate from = today.withDayOfMonth(1);
        LocalDate to = today;
        if (fromParam != null && !fromParam.isBlank()) {
            from = LocalDate.parse(fromParam.trim());
        }
        if (toParam != null && !toParam.isBlank()) {
            to = LocalDate.parse(toParam.trim());
        }
        if (from.getYear() < 1 || to.getYear() > 9999) {
            throw new IllegalArgumentException(
                    "Năm thống kê không hợp lệ"
            );
        }
        if (from.isAfter(to)) {
            throw new IllegalArgumentException(
                    "Ngày bắt đầu không được sau ngày kết thúc"
            );
        }

        return new RevenueQuery(from, to);
    }

    private void showPage(HttpServletRequest req, HttpServletResponse resp, RevenueQuery query)
            throws ServletException, IOException {

        // Kỳ báo cáo theo ngày thu, kể cả đơn đã thanh toán đang giao.
        RevenueResponse revenue = statisticsService.summary(
                query.from(),
                query.to()
        );

        // Ba báo cáo này tính toàn kỳ, không áp dụng bộ lọc ngày.
        List<SalesGroupResponse> topProducts = statisticsService.topProducts(DEFAULT_LIMIT);
        List<SalesGroupResponse> byCategory = statisticsService.byCategory();
        List<SalesGroupResponse> byBrand = statisticsService.byBrand();

        req.setAttribute("from", query.from());
        req.setAttribute("to", query.to());

        req.setAttribute("revenue", revenue);
        req.setAttribute("topProducts", topProducts);
        req.setAttribute("byCategory", byCategory);
        req.setAttribute("byBrand", byBrand);

        // Forward để JSP sử dụng các DTO vừa gán vào request.
        req.getRequestDispatcher("/pages/admin/revenue.jsp")
                .forward(req, resp);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (getAdminId(req, resp) == null) {
            return;
        }
        RevenueQuery query;
        try {
            query = readRevenueQuery(req);

        } catch (DateTimeException | IllegalArgumentException e) {
            // Báo lỗi 400 và tải lại báo cáo từ đầu tháng đến hôm nay.
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            req.setAttribute("error", "Khoảng ngày không hợp lệ. Đang hiển thị tháng hiện tại."
            );
            LocalDate today = LocalDate.now(VN_ZONE);
            query = new RevenueQuery(
                    today.withDayOfMonth(1),
                    today
            );
        }

        showPage(req, resp, query);
    }
}
