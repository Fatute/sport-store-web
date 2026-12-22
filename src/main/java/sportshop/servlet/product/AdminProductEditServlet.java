package sportshop.servlet.product;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import sportshop.dto.product.ProductDetailResponse;
import sportshop.dto.product.ProductRequest;
import sportshop.service.product.AdminProductService;
import sportshop.service.product.CatalogService;

import java.io.IOException;
import java.util.NoSuchElementException;

@WebServlet("/admin/product-edit")
@MultipartConfig(maxFileSize = 5 * 1024 * 1024)
public class AdminProductEditServlet extends HttpServlet {
    private final AdminProductService adminProductService = new AdminProductService();
    private final CatalogService catalogService = new CatalogService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!ProductServletHelper.requireAdmin(req, resp)) {
            return;
        }
        String productId = ProductServletHelper.trim(req.getParameter("productId"));
        try {
            ProductDetailResponse product = adminProductService.get(productId);
            req.setAttribute("product", product);
            req.setAttribute("categories", catalogService.listCategories());
            req.getRequestDispatcher("/pages/admin/product-edit.jsp").forward(req, resp);
        } catch (IllegalArgumentException | NoSuchElementException e) {
            ProductServletHelper.setFlashError(req, e.getMessage());
            resp.sendRedirect(req.getContextPath() + "/admin/products");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!ProductServletHelper.requireAdmin(req, resp)) {
            return;
        }
        req.setCharacterEncoding("UTF-8");

        String action = req.getParameter("action");
        if ("addVariant".equals(action)) {
            req.setAttribute("product", ProductServletHelper.buildDraftProduct(req));
            req.setAttribute("categories", catalogService.listCategories());
            req.getRequestDispatcher("/pages/admin/product-edit.jsp").forward(req, resp);
            return;
        }

        String productId = ProductServletHelper.trim(req.getParameter("productId"));
        try {
            ProductRequest input = ProductServletHelper.readProductRequest(req, getServletContext(), false);
            ProductDetailResponse updated = adminProductService.update(productId, input);
            boolean active = !"false".equalsIgnoreCase(req.getParameter("active"));
            if (updated.active() != active) {
                adminProductService.setActive(updated.productId(), active);
            }
            ProductServletHelper.setFlashSuccess(req, "Đã cập nhật sản phẩm");
            resp.sendRedirect(req.getContextPath() + "/admin/products");
        } catch (IllegalArgumentException | IllegalStateException | NoSuchElementException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("product", ProductServletHelper.buildDraftProduct(req));
            req.setAttribute("categories", catalogService.listCategories());
            req.getRequestDispatcher("/pages/admin/product-edit.jsp").forward(req, resp);
        }
    }
}
