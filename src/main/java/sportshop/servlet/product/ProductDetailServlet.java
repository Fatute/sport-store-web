package sportshop.servlet.product;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import sportshop.dao.product.ReviewDAO;
import sportshop.dto.cart.ReviewPageResponse;
import sportshop.dto.cart.ReviewResponse;
import sportshop.dto.product.ProductCardResponse;
import sportshop.dto.product.ProductDetailResponse;
import sportshop.dto.product.ProductQuery;
import sportshop.dto.product.VariantResponse;
import sportshop.model.product.Review;
import sportshop.service.cart.ReviewService;
import sportshop.service.product.ProductService;
import sportshop.util.CsrfToken;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;

@WebServlet("/product-detail")
public class ProductDetailServlet extends HttpServlet {
    private final ProductService productService = new ProductService();
    private final ReviewService reviewService = new ReviewService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String productId = ProductServletHelper.trim(req.getParameter("productId"));
        if (ProductServletHelper.isBlank(productId)) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy sản phẩm");
            return;
        }

        ProductDetailResponse product;
        try {
            product = productService.getProductDetail(productId);
        } catch (IllegalArgumentException | NoSuchElementException e) {
            // Sản phẩm không tồn tại hoặc đã ngừng bán thì trả HTTP 404 và dừng xử lý.
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
            return;
        }

        // Chỉ cho phép mua các biến thể đang bán và còn tồn kho.
        List<VariantResponse> availableVariants = new ArrayList<>();
        if (product.variants() != null) {
            for (VariantResponse v : product.variants()) {
                if (v.active() && v.stock() > 0) {
                    availableVariants.add(v);
                }
            }
        }

        List<VariantResponse> priceSource = !availableVariants.isEmpty()
                ? availableVariants
                : (product.variants() == null ? List.of() : product.variants());
        BigDecimal minPrice = null;
        BigDecimal maxPrice = null;
        for (VariantResponse v : priceSource) {
            if (v.price() == null) {
                continue;
            }
            if (minPrice == null || v.price().compareTo(minPrice) < 0) {
                minPrice = v.price();
            }
            if (maxPrice == null || v.price().compareTo(maxPrice) > 0) {
                maxPrice = v.price();
            }
        }
        if (minPrice == null) {
            minPrice = product.basePrice();
            maxPrice = product.basePrice();
        }

        ReviewPageResponse reviews = reviewService.list(product.productId());
        Set<String> ownedReviewIds = findOwnedReviewIds(req, product.productId());

        // Thống kê số lượng và phần trăm cho từng mức 1–5 sao để vẽ thanh tỉ lệ.
        long[] ratingCounts = new long[6];
        if (reviews != null && reviews.items() != null) {
            for (ReviewResponse r : reviews.items()) {
                if (r.rating() >= 1 && r.rating() <= 5) {
                    ratingCounts[r.rating()]++;
                }
            }
        }
        int[] ratingPercents = new int[6];
        long totalReviews = reviews == null ? 0 : reviews.count();
        if (totalReviews > 0) {
            for (int star = 1; star <= 5; star++) {
                ratingPercents[star] = (int) Math.round((ratingCounts[star] * 100.0) / totalReviews);
            }
        }

        // Lấy tối đa 4 sản phẩm cùng danh mục (bỏ sản phẩm đang xem).
        List<ProductCardResponse> relatedProducts = loadRelatedProducts(product);

        req.setAttribute("product", product);
        req.setAttribute("availableVariants", availableVariants);
        req.setAttribute("hasAvailableVariant", !availableVariants.isEmpty());
        req.setAttribute("mainImageUrl", ProductServletHelper.pickMainImageUrl(req.getContextPath(), product));
        req.setAttribute("minPrice", minPrice);
        req.setAttribute("maxPrice", maxPrice);
        req.setAttribute("hasPriceRange", minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) < 0);
        req.setAttribute("reviews", reviews);
        req.setAttribute("ownedReviewIds", ownedReviewIds);
        req.setAttribute("ratingCounts", ratingCounts);
        req.setAttribute("ratingPercents", ratingPercents);
        req.setAttribute("relatedProducts", relatedProducts);
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute("customerId") instanceof String id && !id.isBlank()) {
            req.setAttribute("csrfToken", CsrfToken.getOrCreate(session));
        }
        req.getRequestDispatcher("/pages/product-detail.jsp").forward(req, resp);
    }

    private List<ProductCardResponse> loadRelatedProducts(ProductDetailResponse product) {
        if (product == null || product.category() == null || ProductServletHelper.isBlank(product.category().categoryId())) {
            return List.of();
        }
        ProductQuery query = new ProductQuery(null, product.category().categoryId(), null, null, null, null, 1, 5);
        List<ProductCardResponse> candidates = productService.listProducts(query).items();
        List<ProductCardResponse> related = new ArrayList<>();
        for (ProductCardResponse item : candidates) {
            if (!product.productId().equals(item.productId())) {
                related.add(item);
                if (related.size() == 4) {
                    break;
                }
            }
        }
        return related;
    }

    // Xác định các đánh giá thuộc về tài khoản đang đăng nhập để chỉ hiện nút sửa/xóa cho tác giả.
    private Set<String> findOwnedReviewIds(HttpServletRequest req, String productId) {
        HttpSession session = req.getSession(false);
        if (session == null || !(session.getAttribute("userId") instanceof String userId) || userId.isBlank()) {
            return Set.of();
        }
        Set<String> owned = new HashSet<>();
        for (Review r : ReviewDAO.findByProductId(productId)) {
            if (r.getUser() != null && userId.equals(r.getUser().getUserId())) {
                owned.add(r.getReviewId());
            }
        }
        return owned;
    }
}
