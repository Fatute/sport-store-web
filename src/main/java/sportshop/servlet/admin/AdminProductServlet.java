package sportshop.servlet.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import sportshop.dto.common.PageResponse;
import sportshop.dto.product.ProductDetailResponse;
import sportshop.service.product.AdminProductService;
import sportshop.dto.product.ProductQuery;

import java.io.IOException;
import java.util.NoSuchElementException;
import java.util.UUID;

// Quản lý danh sách và trạng thái bán. AdminFilter kiểm tra quyền ADMIN cho /admin/* trước khi gọi Servlet.
@WebServlet("/admin/products")
public class AdminProductServlet extends HttpServlet {
    // Service dùng chung giữa các request. Dữ liệu riêng của từng lần tìm kiếm được giữ trong biến cục bộ.
    private final AdminProductService adminProductService =  new AdminProductService();
    // Số sản phẩm tối đa trên mỗi trang, dùng cả khi kiểm tra số trang và truy vấn.
    private static final int PAGE_SIZE = 12;

    // Đọc tham số page từ URL. Nếu thiếu, sai định dạng hoặc ngoài phạm vi cho phép thì về trang 1.
    private int parsePage(String value) {
        try {
            int page = Integer.parseInt(value);

            // Giới hạn số trang để phép tính (page - 1) * PAGE_SIZE trong DAO không tràn kiểu int.
            return page > 0 && page <= Integer.MAX_VALUE / PAGE_SIZE
                    ? page : 1;

        } catch (NumberFormatException e) {
            return 1;
        }
    }

    /** GET tìm sản phẩm theo tên và chuyển kết quả phân trang sang JSP quản trị. */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
        throws ServletException, IOException {

        // GET nhận từ khóa tìm kiếm và số trang từ URL hoặc form tìm kiếm.
        String keyword = req.getParameter("keyword");
        int page = parsePage(req.getParameter("page"));
        int size = PAGE_SIZE;

        // Năm giá trị null lần lượt bỏ qua danh mục, thương hiệu, giá tối thiểu, giá tối đa và sắp xếp tùy chọn.
        ProductQuery query = new ProductQuery(keyword, null, null
        , null, null, null, page, size);

        // Admin được xem cả sản phẩm đang bán và đã ẩn. items() chỉ chứa sản phẩm của trang hiện tại.
        PageResponse<ProductDetailResponse> result = adminProductService.list(query);
        // Chia số thực rồi làm tròn lên để tính cả trang cuối chưa đủ PAGE_SIZE sản phẩm.
        long totalPages = (long) Math.ceil((double) result.total() / result.size());

        // Vẫn cho phép trang 1 hiển thị danh sách rỗng khi không có kết quả.
        if (page > 1 && page > totalPages) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND,
                    "Trang sản phẩm không tồn tại.");
            return;
        }
        
        HttpSession session = req.getSession();
        // Tạo token CSRF một lần trong phiên để các form bật/ngừng bán gửi lại qua trường csrf.
        if (session.getAttribute("productToken") == null) {
            session.setAttribute("productToken", UUID.randomUUID().toString());
        }

        // JSP duyệt products, giữ keyword trong ô tìm kiếm và dùng các thuộc tính còn lại để phân trang.
        req.setAttribute("products", result.items());
        req.setAttribute("keyword", keyword);
        req.setAttribute("currentPage", result.page());
        req.setAttribute("totalPages", totalPages);
        req.setAttribute("totalProducts", result.total());

        // Chuyển thông báo từ POST sang request này rồi xóa khỏi session để tải lại trang không hiện lần nữa.
        req.setAttribute("success",
                session.getAttribute("productSuccess"));

        session.removeAttribute("productSuccess");

        // Forward giữ nguyên request để JSP đọc được các thuộc tính vừa gán.
        req.getRequestDispatcher("/pages/admin/products.jsp")
                .forward(req, resp);
    }

    /** POST kiểm tra form, cập nhật trạng thái bán và chuyển về danh sách để tránh gửi lại form khi tải lại. */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        // Chỉ lấy phiên hiện có để kiểm tra token đã cấp khi hiển thị trang.
        HttpSession session = req.getSession(false);
        if (session == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        // Từ chối cập nhật nếu token trong form không khớp với token của phiên đăng nhập.
        String token = (String) session.getAttribute("productToken");
        if (token == null || !token.equals(req.getParameter("csrf"))) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "Yêu cầu không hợp lệ.");
            return;
        }

        // Form gửi mã sản phẩm và trạng thái mong muốn sau khi bấm nút.
        String productId = req.getParameter("productId");
        String activeParam = req.getParameter("active");

        if (productId == null || productId.isBlank()) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST,
                    "Mã sản phẩm không hợp lệ.");
            return;
        }

        // Kiểm tra trước vì Boolean.parseBoolean cũng trả về false khi chuỗi sai định dạng hoặc null.
        if (!"true".equals(activeParam) && !"false".equals(activeParam)) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST,
                    "Trạng thái sản phẩm không hợp lệ.");
            return;
        }
        boolean active = Boolean.parseBoolean(activeParam);

        // Trả 404 khi không tìm thấy sản phẩm và 400 khi Service từ chối dữ liệu đầu vào.
        try {
            // Đổi trạng thái bán và giữ lại sản phẩm để bảo toàn lịch sử đơn hàng.
            adminProductService.setActive(productId, active);

            String message = active
                    ? "Đã bật bán sản phẩm."
                    : "Đã ngừng bán sản phẩm.";

            // Lưu thông báo trong session vì redirect sẽ tạo một request GET mới.
            session.setAttribute("productSuccess", message);

        } catch (NoSuchElementException e) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND,
                    "Không tìm thấy sản phẩm.");
            return;

        } catch (IllegalArgumentException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST,
                    "Dữ liệu sản phẩm không hợp lệ.");
            return;
        }

        resp.sendRedirect(
                req.getContextPath() + "/admin/products"
        );
    }
}
