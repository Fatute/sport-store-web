package sportshop.servlet.customer;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import sportshop.dto.auth.PreferencesResponse;
import sportshop.dto.product.BrandResponse;
import sportshop.dto.product.CategoryResponse;
import sportshop.dto.product.ProductCardResponse;
import sportshop.service.customer.PreferenceOptions;
import sportshop.service.customer.ProfileService;
import sportshop.service.product.CatalogService;
import sportshop.service.product.ProductService;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@WebServlet("/preferences")
public class PreferencesServlet extends HttpServlet {
    private static final String CSRF_SESSION_KEY = "preferencesCsrfToken";
    private static final int PREVIEW_LIMIT = 4;

    private final ProfileService profileService = new ProfileService();
    private final CatalogService catalogService = new CatalogService();
    private final ProductService productService = new ProductService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (!isLoggedIn(session)) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        String customerId = resolveCustomerId(session);
        if (customerId == null) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Chỉ khách hàng mới có thể chọn sở thích.");
            return;
        }

        List<BrandResponse> brands = catalogService.listBrands();
        List<CategoryResponse> categories = catalogService.listCategories();

        PreferencesResponse rawPrefs;
        try {
            rawPrefs = profileService.getPreferences(customerId);
        } catch (IllegalArgumentException e) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, e.getMessage());
            return;
        }

        List<String> sports = PreferenceOptions.normalizeStoredSports(rawPrefs.sports());
        List<String> brandIds = PreferenceOptions.normalizeStoredBrands(rawPrefs.brands(), brands);
        PreferencesResponse preferences = new PreferencesResponse(sports, brandIds);

        List<String> matchedCategories = PreferenceOptions.matchCategoriesForSports(sports, categories);
        List<ProductCardResponse> recommendations =
                productService.listRecommendedProducts(brandIds, matchedCategories, PREVIEW_LIMIT);

        req.setAttribute("preferences", preferences);
        req.setAttribute("brands", brands);
        req.setAttribute("recommendations", recommendations);
        req.setAttribute("csrfToken", getOrCreateCsrfToken(session));
        req.getRequestDispatcher("/pages/preferences.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        HttpSession session = req.getSession(false);
        if (!isLoggedIn(session)) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        String customerId = resolveCustomerId(session);
        if (customerId == null) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Chỉ khách hàng mới có thể cập nhật sở thích.");
            return;
        }

        // Kiểm tra token CSRF đơn giản gắn theo phiên đăng nhập.
        String expectedToken = (String) session.getAttribute(CSRF_SESSION_KEY);
        String submittedToken = req.getParameter("csrfToken");
        if (expectedToken == null || submittedToken == null || !expectedToken.equals(submittedToken)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Yêu cầu không hợp lệ (thiếu hoặc sai CSRF token).");
            return;
        }

        // Khi khách bỏ chọn hết, trình duyệt không gửi field -> chuyển thành danh sách rỗng.
        List<String> sports = parseValidSports(req.getParameterValues("sports"));
        if (sports == null) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Bộ môn yêu thích không hợp lệ.");
            return;
        }

        List<String> brands = parseValidBrands(req.getParameterValues("brands"), catalogService.listBrands());
        if (brands == null) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Thương hiệu yêu thích không hợp lệ.");
            return;
        }

        try {
            profileService.updatePreferences(customerId, sports, brands);
        } catch (IllegalArgumentException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
            return;
        }

        resp.sendRedirect(req.getContextPath() + "/home");
    }

    private List<String> parseValidSports(String[] rawSports) {
        if (rawSports == null || rawSports.length == 0) {
            return List.of();
        }
        Set<String> valid = new LinkedHashSet<>();
        for (String sport : rawSports) {
            if (!PreferenceOptions.isValidSportCode(sport)) {
                return null;
            }
            valid.add(sport.trim().toLowerCase(Locale.ROOT));
        }
        return new ArrayList<>(valid);
    }

    private List<String> parseValidBrands(String[] rawBrands, List<BrandResponse> allBrands) {
        if (rawBrands == null || rawBrands.length == 0) {
            return List.of();
        }
        Set<String> valid = new LinkedHashSet<>();
        for (String rawBrand : rawBrands) {
            String brandId = PreferenceOptions.findBrandId(rawBrand, allBrands);
            if (brandId == null) {
                return null;
            }
            valid.add(brandId);
        }
        return new ArrayList<>(valid);
    }

    private boolean isLoggedIn(HttpSession session) {
        return session != null
                && session.getAttribute("userId") instanceof String userId
                && !userId.isBlank();
    }

    private String resolveCustomerId(HttpSession session) {
        Object role = session.getAttribute("role");
        if (role != null && !"CUSTOMER".equals(role)) {
            return null;
        }
        Object customerId = session.getAttribute("customerId");
        if (customerId instanceof String id && !id.isBlank()) {
            return id;
        }
        return null;
    }

    private String getOrCreateCsrfToken(HttpSession session) {
        Object existing = session.getAttribute(CSRF_SESSION_KEY);
        if (existing instanceof String token && !token.isBlank()) {
            return token;
        }
        String token = UUID.randomUUID().toString();
        session.setAttribute(CSRF_SESSION_KEY, token);
        return token;
    }
}
