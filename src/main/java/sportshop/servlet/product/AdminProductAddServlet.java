package sportshop.servlet.product;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import sportshop.dto.product.ProductDetailResponse;
import sportshop.dto.product.ProductQuery;
import sportshop.dto.product.ProductRequest;
import sportshop.service.product.AdminProductService;
import sportshop.service.product.CatalogService;

import java.io.IOException;
import java.util.NoSuchElementException;

@WebServlet("/admin/product-add")
@MultipartConfig(maxFileSize = 5 * 1024 * 1024)
public class AdminProductAddServlet extends HttpServlet {
    private final AdminProductService adminProductService = new AdminProductService();
    private final CatalogService catalogService = new CatalogService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!ProductServletHelper.requireAdmin(req, resp)) {
            return;
        }
        loadFormData(req);
        req.getRequestDispatcher("/pages/admin/product-add.jsp").forward(req, resp);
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
            loadFormData(req);
            req.getRequestDispatcher("/pages/admin/product-add.jsp").forward(req, resp);
            return;
        }

        try {
            ProductRequest input = ProductServletHelper.readProductRequest(req, getServletContext(), true);
            ProductDetailResponse created = adminProductService.create(input);
            if ("false".equalsIgnoreCase(req.getParameter("active"))) {
                adminProductService.setActive(created.productId(), false);
            }
            ProductServletHelper.setFlashSuccess(req, "Đã thêm sản phẩm mới");
            resp.sendRedirect(req.getContextPath() + "/admin/products");
        } catch (IllegalArgumentException | IllegalStateException | NoSuchElementException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("product", ProductServletHelper.buildDraftProduct(req));
            loadFormData(req);
            req.getRequestDispatcher("/pages/admin/product-add.jsp").forward(req, resp);
        }
    }

    private void loadFormData(HttpServletRequest req) {
        ProductQuery query = new ProductQuery(null, null, null, null, null, null, 1, 50);
        req.setAttribute("products", adminProductService.list(query).items());
        req.setAttribute("categories", catalogService.listCategories());
    }
}
