package sportshop.servlet.product;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import sportshop.dto.admin.SalesGroupResponse;
import sportshop.dto.auth.PreferencesResponse;
import sportshop.dto.product.ProductCardResponse;
import sportshop.dto.product.ProductQuery;
import sportshop.service.admin.StatisticsService;
import sportshop.service.customer.PreferenceOptions;
import sportshop.service.customer.ProfileService;
import sportshop.service.product.CatalogService;
import sportshop.service.product.ProductService;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/home")
public class HomeServlet extends HttpServlet {
    private static final int SECTION_LIMIT = 4;

    private final ProductService productService = new ProductService();
    private final CatalogService catalogService = new CatalogService();
    private final StatisticsService statisticsService = new StatisticsService();
    private final ProfileService profileService = new ProfileService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        ProductQuery query = new ProductQuery(null, null, null, null, null, null, 1, 12);
        List<ProductCardResponse> all = productService.listProducts(query).items();
        List<ProductCardResponse> featured = all.size() > SECTION_LIMIT ? all.subList(0, SECTION_LIMIT) : all;

        // Chỉ hiển thị nhãn "Bán chạy" khi có dữ liệu số lượng bán thực tế từ đơn đã hoàn tất.
        List<ProductCardResponse> realBestsellers = loadRealBestsellers();
        boolean hasRealBestsellers = !realBestsellers.isEmpty();
        List<ProductCardResponse> bestsellers = hasRealBestsellers ? realBestsellers : featured;

        // Ưu tiên sản phẩm đang bán khớp thương hiệu và bộ môn khách hàng đã chọn.
        List<ProductCardResponse> personalized = loadRecommendations(req);
        boolean hasPersonalizedRecommendations = !personalized.isEmpty();
        List<ProductCardResponse> recommendations = hasPersonalizedRecommendations ? personalized : featured;

        ProductCardResponse heroProduct = !bestsellers.isEmpty() ? bestsellers.get(0) : null;

        req.setAttribute("heroProduct", heroProduct);
        req.setAttribute("hasRealBestsellers", hasRealBestsellers);
        req.setAttribute("bestsellers", bestsellers);
        req.setAttribute("hasPersonalizedRecommendations", hasPersonalizedRecommendations);
        req.setAttribute("recommendations", recommendations);
        req.setAttribute("products", all);
        req.getRequestDispatcher("/pages/home.jsp").forward(req, resp);
    }

    private List<ProductCardResponse> loadRealBestsellers() {
        List<SalesGroupResponse> topSales = statisticsService.topProducts(SECTION_LIMIT);
        List<String> topIds = new ArrayList<>();
        for (SalesGroupResponse item : topSales) {
            if (item.groupId() != null && item.unitsSold() != null && item.unitsSold() > 0) {
                topIds.add(item.groupId());
            }
        }
        return productService.listActiveCardsByIds(topIds);
    }

    private List<ProductCardResponse> loadRecommendations(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null || !(session.getAttribute("customerId") instanceof String customerId) || customerId.isBlank()) {
            return List.of();
        }
        PreferencesResponse prefs;
        try {
            prefs = profileService.getPreferences(customerId);
        } catch (IllegalArgumentException e) {
            return List.of();
        }
        List<String> favSports = PreferenceOptions.normalizeStoredSports(prefs.sports());
        List<String> favBrands = PreferenceOptions.normalizeStoredBrands(prefs.brands(), catalogService.listBrands());
        List<String> matchedCategories =
                PreferenceOptions.matchCategoriesForSports(favSports, catalogService.listCategories());
        return productService.listRecommendedProducts(favBrands, matchedCategories, SECTION_LIMIT);
    }
}
