package sportshop.filter;

import jakarta.persistence.PersistenceException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

@WebFilter({"/admin/products", "/admin/product-add", "/admin/product-edit",
        "/admin/inventory", "/admin/revenue"})
public class AdminDataErrorFilter extends HttpFilter {
    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        try {
            chain.doFilter(req, resp);
        } catch (RuntimeException | ServletException ex) {
            if (!isDatabaseFailure(ex) || resp.isCommitted()) {
                throw ex;
            }

            String path = req.getServletPath();
            // Không ghi nội dung truy vấn, mật khẩu hoặc dữ liệu của form vào log.
            String state = "";
            for (Throwable cause = ex; cause != null; cause = cause.getCause()) {
                if (cause instanceof SQLException sql) {
                    state = " SQLState=" + sql.getSQLState();
                    break;
                }
            }
            getServletContext().log("TV05 " + req.getMethod() + " " + path
                    + " " + ex.getClass().getName() + state);

            boolean write = "POST".equals(req.getMethod());
            String message = switch (path) {
                case "/admin/revenue" -> "Không thể tải báo cáo doanh thu. Vui lòng thử lại sau.";
                case "/admin/inventory" -> write
                        ? "Chưa xác nhận được kết quả ghi phiếu. Hãy kiểm tra lịch sử nhập xuất trước khi tạo lại phiếu."
                        : "Không thể tải dữ liệu kho. Vui lòng thử lại sau.";
                default -> write
                        ? "Chưa xác nhận được kết quả lưu sản phẩm. Hãy kiểm tra danh sách sản phẩm trước khi lưu lại."
                        : "Không thể tải dữ liệu sản phẩm. Vui lòng thử lại sau.";
            };
            String target = switch (path) {
                case "/admin/revenue", "/admin/inventory" -> path;
                default -> "/admin/products";
            };
            resp.resetBuffer();
            resp.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            resp.setHeader("Cache-Control", "no-store");
            req.setAttribute("dataMessage", message);
            req.setAttribute("returnPath", target);
            req.getRequestDispatcher("/WEB-INF/admin-data-error.jsp").forward(req, resp);
        }
    }

    private boolean isDatabaseFailure(Throwable ex) {
        for (Throwable cause = ex; cause != null; cause = cause.getCause()) {
            if (cause instanceof PersistenceException || cause instanceof SQLException
                    || cause instanceof org.eclipse.persistence.exceptions.DatabaseException) {
                return true;
            }
        }
        return false;
    }
}
