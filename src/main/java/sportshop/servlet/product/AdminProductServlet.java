package sportshop.servlet.product;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import sportshop.dto.common.PageResponse;
import sportshop.dto.product.ProductDetailResponse;
import sportshop.dto.product.ProductQuery;
import sportshop.service.product.AdminProductService;

import java.io.IOException;
import java.util.NoSuchElementException;

@WebServlet("/admin/products")
public class AdminProductServlet extends HttpServlet {
    private final AdminProductService adminProductService = new AdminProductService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!ProductServletHelper.requireAdmin(req, resp)) {
            return;
        }
        ProductServletHelper.moveFlashToRequest(req);

        String keyword = ProductServletHelper.trim(req.getParameter("keyword"));
        int page = ProductServletHelper.parseInt(req.getParameter("page"), 1);
        ProductQuery query = new ProductQuery(keyword, null, null, null, null, null, page, 50);

        PageResponse<ProductDetailResponse> result = adminProductService.list(query);
        req.setAttribute("products", result.items());
        req.setAttribute("pageResult", result);
        req.getRequestDispatcher("/pages/admin/products.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!ProductServletHelper.requireAdmin(req, resp)) {
            return;
        }
        req.setCharacterEncoding("UTF-8");

        String productId = ProductServletHelper.trim(req.getParameter("productId"));
        boolean active = Boolean.parseBoolean(req.getParameter("active"));
        try {
            adminProductService.setActive(productId, active);
            ProductServletHelper.setFlashSuccess(req, active ? "Đã hiển thị sản phẩm" : "Đã ẩn sản phẩm");
        } catch (IllegalArgumentException | NoSuchElementException e) {
            ProductServletHelper.setFlashError(req, e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/admin/products");
    }
}
