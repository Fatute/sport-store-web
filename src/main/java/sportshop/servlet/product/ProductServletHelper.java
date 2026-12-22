package sportshop.servlet.product;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;
import sportshop.dto.product.BrandResponse;
import sportshop.dto.product.CategoryResponse;
import sportshop.dto.product.ProductDetailResponse;
import sportshop.dto.product.ProductImageRequest;
import sportshop.dto.product.ProductRequest;
import sportshop.dto.product.VariantRequest;
import sportshop.dto.product.VariantResponse;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

final class ProductServletHelper {
    private static final String FLASH_SUCCESS = "flashSuccess";
    private static final String FLASH_ERROR = "flashError";

    private ProductServletHelper() {
    }

    static boolean requireAdmin(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session == null || (session.getAttribute("userId") == null && session.getAttribute("adminId") == null)) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return false;
        }
        String role = (String) session.getAttribute("role");
        if (!"ADMIN".equalsIgnoreCase(role)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Không có quyền quản trị");
            return false;
        }
        return true;
    }

    static void setFlashSuccess(HttpServletRequest req, String message) {
        req.getSession(true).setAttribute(FLASH_SUCCESS, message);
    }

    static void setFlashError(HttpServletRequest req, String message) {
        req.getSession(true).setAttribute(FLASH_ERROR, message);
    }

    static void moveFlashToRequest(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) {
            return;
        }
        Object success = session.getAttribute(FLASH_SUCCESS);
        if (success != null) {
            req.setAttribute("success", success);
            session.removeAttribute(FLASH_SUCCESS);
        }
        Object error = session.getAttribute(FLASH_ERROR);
        if (error != null) {
            req.setAttribute("error", error);
            session.removeAttribute(FLASH_ERROR);
        }
    }

    static ProductRequest readProductRequest(HttpServletRequest req, ServletContext context, boolean creating)
            throws IOException, ServletException {
        String productName = trim(req.getParameter("productName"));
        String gender = trim(req.getParameter("gender"));
        BigDecimal basePrice = parseRequiredMoney(req.getParameter("basePrice"), "Giá bán không hợp lệ");
        String categoryId = trim(req.getParameter("categoryId"));
        String brandId = trim(req.getParameter("brandId"));

        List<VariantRequest> variants = readVariants(req, basePrice);
        List<ProductImageRequest> images = readUploadedImage(req, context, creating);
        return new ProductRequest(productName, gender, basePrice, categoryId, brandId, variants, images);
    }

    static ProductDetailResponse buildDraftProduct(HttpServletRequest req) {
        String productId = trim(req.getParameter("productId"));
        String productName = trim(req.getParameter("productName"));
        String gender = trim(req.getParameter("gender"));
        BigDecimal basePrice = parseOptionalMoney(req.getParameter("basePrice"));
        String categoryId = trim(req.getParameter("categoryId"));
        String brandId = trim(req.getParameter("brandId"));
        boolean active = !"false".equalsIgnoreCase(req.getParameter("active"));

        List<VariantResponse> variants = new ArrayList<>();
        String[] ids = req.getParameterValues("variantId");
        String[] skus = req.getParameterValues("variantSku");
        String[] sizes = req.getParameterValues("variantSize");
        String[] colors = req.getParameterValues("variantColor");
        String[] prices = req.getParameterValues("variantPrice");

        int count = skus == null ? 0 : skus.length;
        for (int i = 0; i < count; i++) {
            String id = (ids != null && i < ids.length) ? trim(ids[i]) : null;
            String sku = trim(skus[i]);
            String size = (sizes != null && i < sizes.length) ? trim(sizes[i]) : "";
            String color = (colors != null && i < colors.length) ? trim(colors[i]) : "";
            BigDecimal price = (prices != null && i < prices.length) ? parseOptionalMoney(prices[i]) : basePrice;
            if (!isBlank(sku) || !isBlank(size) || !isBlank(color)) {
                variants.add(new VariantResponse(id, productId, sku, size, color, price, active, 0, null));
            }
        }

        String newSku = trim(req.getParameter("newSku"));
        String newSize = trim(req.getParameter("newSize"));
        String newColor = trim(req.getParameter("newColor"));
        BigDecimal newPrice = parseOptionalMoney(req.getParameter("newPrice"));
        if (!isBlank(newSku) || !isBlank(newSize) || !isBlank(newColor)) {
            variants.add(new VariantResponse(null, productId, newSku, newSize, newColor, newPrice, active, 0, null));
        }

        BrandResponse brand = brandId == null ? null : new BrandResponse(brandId, null, null);
        CategoryResponse category = categoryId == null ? null : new CategoryResponse(categoryId, null, null, null);
        return new ProductDetailResponse(productId, productName, gender, brand, category, basePrice, active, variants, List.of());
    }

    static BigDecimal parseOptionalMoney(String value) {
        if (isBlank(value)) {
            return null;
        }
        try {
            return new BigDecimal(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    static int parseInt(String value, int defaultValue) {
        if (isBlank(value)) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    static String trim(String value) {
        return value == null ? null : value.trim();
    }

    static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private static BigDecimal parseRequiredMoney(String value, String errorMessage) {
        if (isBlank(value)) {
            throw new IllegalArgumentException(errorMessage);
        }
        try {
            return new BigDecimal(value.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(errorMessage);
        }
    }

    private static List<VariantRequest> readVariants(HttpServletRequest req, BigDecimal fallbackPrice) {
        List<VariantRequest> list = new ArrayList<>();
        String[] ids = req.getParameterValues("variantId");
        String[] skus = req.getParameterValues("variantSku");
        String[] sizes = req.getParameterValues("variantSize");
        String[] colors = req.getParameterValues("variantColor");
        String[] prices = req.getParameterValues("variantPrice");

        int count = skus == null ? 0 : skus.length;
        for (int i = 0; i < count; i++) {
            String sku = trim(skus[i]);
            String size = (sizes != null && i < sizes.length) ? trim(sizes[i]) : null;
            String color = (colors != null && i < colors.length) ? trim(colors[i]) : null;
            String priceText = (prices != null && i < prices.length) ? trim(prices[i]) : null;
            if (isBlank(sku) && isBlank(size) && isBlank(color) && isBlank(priceText)) {
                continue;
            }
            String id = (ids != null && i < ids.length) ? trim(ids[i]) : null;
            BigDecimal price = isBlank(priceText)
                    ? fallbackPrice
                    : parseRequiredMoney(priceText, "Giá biến thể không hợp lệ");
            list.add(new VariantRequest(id, sku, size, color, price));
        }

        String newSku = trim(req.getParameter("newSku"));
        String newSize = trim(req.getParameter("newSize"));
        String newColor = trim(req.getParameter("newColor"));
        String newPriceText = trim(req.getParameter("newPrice"));
        if (!isBlank(newSku) || !isBlank(newSize) || !isBlank(newColor) || !isBlank(newPriceText)) {
            BigDecimal price = isBlank(newPriceText)
                    ? fallbackPrice
                    : parseRequiredMoney(newPriceText, "Giá biến thể mới không hợp lệ");
            list.add(new VariantRequest(null, newSku, newSize, newColor, price));
        }

        return list;
    }

    private static List<ProductImageRequest> readUploadedImage(HttpServletRequest req, ServletContext context, boolean creating)
            throws IOException, ServletException {
        Part part = req.getPart("image");
        if (part == null || part.getSize() == 0) {
            return creating ? List.of() : null;
        }
        String contentType = part.getContentType();
        String ext;
        if ("image/png".equalsIgnoreCase(contentType)) {
            ext = ".png";
        } else if ("image/jpeg".equalsIgnoreCase(contentType)) {
            ext = ".jpg";
        } else {
            throw new IllegalArgumentException("Chỉ chấp nhận ảnh PNG hoặc JPG");
        }
        if (part.getSize() > 5L * 1024 * 1024) {
            throw new IllegalArgumentException("Ảnh tối đa 5 MB");
        }

        String uploadsDir = context.getRealPath("/images/uploads");
        if (uploadsDir == null) {
            return creating ? List.of() : null;
        }
        Path folder = Path.of(uploadsDir);
        Files.createDirectories(folder);
        String fileName = "prod-" + UUID.randomUUID().toString().substring(0, 8) + ext;
        try (InputStream in = part.getInputStream()) {
            Files.copy(in, folder.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
        }
        String imageUrl = req.getContextPath() + "/images/uploads/" + fileName;
        return List.of(new ProductImageRequest(null, imageUrl, true));
    }
}
