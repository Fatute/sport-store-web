package sportshop.servlet.product;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import sportshop.dto.common.PageResponse;
import sportshop.dto.product.BrandResponse;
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
        List<CategoryResponse> categories = catalogService.listCategories();
        List<BrandResponse> brands = catalogService.listBrands();

        String keyword = ProductServletHelper.trim(req.getParameter("keyword"));
        String category = resolveCategoryId(req.getParameter("category"), req.getParameter("cat"), categories);
        String brand = resolveBrandId(req.getParameter("brand"), brands);
        String rawSort = ProductServletHelper.trim(req.getParameter("sort"));
        String sort = normalizeSort(rawSort);

        BigDecimal minPrice = ProductServletHelper.parseOptionalMoney(req.getParameter("minPrice"));
        BigDecimal maxPrice = ProductServletHelper.parseOptionalMoney(req.getParameter("maxPrice"));
        String priceRange = ProductServletHelper.trim(req.getParameter("price"));
        if (minPrice == null && maxPrice == null && !ProductServletHelper.isBlank(priceRange)) {
            switch (priceRange) {
                case "low" -> maxPrice = new BigDecimal("500000");
                case "mid" -> {
                    minPrice = new BigDecimal("500000");
                    maxPrice = new BigDecimal("1000000");
                }
                case "high" -> minPrice = new BigDecimal("1000000");
                default -> priceRange = null;
            }
        }

        String availableParam = ProductServletHelper.trim(req.getParameter("available"));
        boolean availableOnly = "true".equalsIgnoreCase(availableParam)
                || "on".equalsIgnoreCase(availableParam)
                || "1".equals(availableParam);

        int size = ProductServletHelper.parseInt(req.getParameter("size"), ProductService.DEFAULT_SIZE);
        if (size <= 0) {
            size = ProductService.DEFAULT_SIZE;
        }
        int page = ProductServletHelper.parseInt(req.getParameter("page"), ProductService.DEFAULT_PAGE);
        if (page < 1 || page > Integer.MAX_VALUE / size) {
            page = ProductService.DEFAULT_PAGE;
        }

        try {
            ProductQuery query = new ProductQuery(keyword, category, brand, minPrice, maxPrice, sort, page, size);
            PageResponse<ProductCardResponse> result = productService.listProducts(query, availableOnly);
            long totalPages = result.total() == 0 ? 0 : (long) Math.ceil((double) result.total() / result.size());

            // Vẫn cho phép trang 1 hiển thị rỗng, nhưng trang > 1 vượt tổng số trang thì trả 404.
            if (page > 1 && page > totalPages) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Trang sản phẩm không tồn tại.");
                return;
            }

            req.setAttribute("products", result.items());
            req.setAttribute("pageResult", result);
            req.setAttribute("currentPage", result.page());
            req.setAttribute("totalPages", totalPages);
            req.setAttribute("totalProducts", result.total());
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("products", List.of());
            req.setAttribute("currentPage", 1);
            req.setAttribute("totalPages", 0L);
            req.setAttribute("totalProducts", 0L);
        }

        req.setAttribute("categories", categories);
        req.setAttribute("brands", brands);
        req.setAttribute("selectedKeyword", keyword);
        req.setAttribute("selectedCategory", category);
        req.setAttribute("selectedBrand", brand);
        req.setAttribute("selectedPrice", priceRange);
        req.setAttribute("selectedAvailable", availableOnly);
        req.setAttribute("selectedSort", rawSort);
        req.getRequestDispatcher("/pages/products.jsp").forward(req, resp);
    }

    private String resolveCategoryId(String categoryParam, String catParam, List<CategoryResponse> categories) {
        String value = !ProductServletHelper.isBlank(categoryParam)
                ? categoryParam.trim()
                : ProductServletHelper.trim(catParam);
        if (ProductServletHelper.isBlank(value)) {
            return null;
        }
        for (CategoryResponse c : categories) {
            if (value.equalsIgnoreCase(c.categoryId())
                    || (c.slug() != null && value.equalsIgnoreCase(c.slug()))) {
                return c.categoryId();
            }
        }
        return value;
    }

    private String resolveBrandId(String brandParam, List<BrandResponse> brands) {
        String value = ProductServletHelper.trim(brandParam);
        if (ProductServletHelper.isBlank(value)) {
            return null;
        }
        for (BrandResponse b : brands) {
            if (value.equalsIgnoreCase(b.brandId())
                    || (b.brandName() != null && value.equalsIgnoreCase(b.brandName()))) {
                return b.brandId();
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
