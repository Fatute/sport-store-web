package sportshop.servlet.product;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import sportshop.dto.common.PageResponse;
import sportshop.dto.product.CategoryResponse;
import sportshop.dto.product.ProductCardResponse;
import sportshop.dto.product.ProductQuery;
import sportshop.service.product.CatalogService;
import sportshop.service.product.ProductService;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

@WebServlet("/products")
public class ProductListServlet extends HttpServlet {
    private final ProductService productService = new ProductService();
    private final CatalogService catalogService = new CatalogService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String keyword = ProductServletHelper.trim(req.getParameter("keyword"));
        String category = resolveCategoryId(req.getParameter("category"), req.getParameter("cat"));
        String brand = ProductServletHelper.trim(req.getParameter("brand"));
        String sort = normalizeSort(req.getParameter("sort"));

        BigDecimal minPrice = ProductServletHelper.parseOptionalMoney(req.getParameter("minPrice"));
        BigDecimal maxPrice = ProductServletHelper.parseOptionalMoney(req.getParameter("maxPrice"));
        String priceRange = req.getParameter("price");
        if (minPrice == null && maxPrice == null && !ProductServletHelper.isBlank(priceRange)) {
            switch (priceRange.trim()) {
                case "low" -> maxPrice = new BigDecimal("500000");
                case "mid" -> {
                    minPrice = new BigDecimal("500000");
                    maxPrice = new BigDecimal("1000000");
                }
                case "high" -> minPrice = new BigDecimal("1000000");
                default -> {
                }
            }
        }

        int page = ProductServletHelper.parseInt(req.getParameter("page"), ProductService.DEFAULT_PAGE);
        int size = ProductServletHelper.parseInt(req.getParameter("size"), ProductService.DEFAULT_SIZE);

        try {
            ProductQuery query = new ProductQuery(keyword, category, brand, minPrice, maxPrice, sort, page, size);
            PageResponse<ProductCardResponse> result = productService.listProducts(query);
            req.setAttribute("products", result.items());
            req.setAttribute("pageResult", result);
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("products", List.of());
        }

        req.setAttribute("categories", catalogService.listCategories());
        req.setAttribute("brands", catalogService.listBrands());
        req.getRequestDispatcher("/pages/products.jsp").forward(req, resp);
    }

    private String resolveCategoryId(String categoryParam, String catParam) {
        String value = !ProductServletHelper.isBlank(categoryParam) ? categoryParam.trim() : ProductServletHelper.trim(catParam);
        if (ProductServletHelper.isBlank(value)) {
            return null;
        }
        for (CategoryResponse c : catalogService.listCategories()) {
            if (value.equalsIgnoreCase(c.categoryId()) || value.equalsIgnoreCase(c.slug())) {
                return c.categoryId();
            }
        }
        return value;
    }

    private String normalizeSort(String sort) {
        if (ProductServletHelper.isBlank(sort)) {
            return null;
        }
        return switch (sort.trim()) {
            case "asc" -> "priceAsc";
            case "desc" -> "priceDesc";
            default -> sort.trim();
        };
    }
}
