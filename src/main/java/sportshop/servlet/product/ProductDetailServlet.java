package sportshop.servlet.product;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import sportshop.dto.cart.ReviewPageResponse;
import sportshop.dto.product.ProductDetailResponse;
import sportshop.service.cart.ReviewService;
import sportshop.service.product.ProductService;

import java.io.IOException;
import java.util.NoSuchElementException;

@WebServlet("/product-detail")
public class ProductDetailServlet extends HttpServlet {
    private final ProductService productService = new ProductService();
    private final ReviewService reviewService = new ReviewService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String productId = ProductServletHelper.trim(req.getParameter("productId"));
        try {
            ProductDetailResponse product = productService.getProductDetail(productId);
            ReviewPageResponse reviews = reviewService.list(product.productId());
            req.setAttribute("product", product);
            req.setAttribute("reviews", reviews);
        } catch (IllegalArgumentException | NoSuchElementException e) {
            req.setAttribute("error", e.getMessage());
        }
        req.getRequestDispatcher("/pages/product-detail.jsp").forward(req, resp);
    }
}
