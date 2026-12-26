package sportshop.servlet.product;

import sportshop.dto.product.ProductDetailResponse;
import sportshop.dto.product.ProductImageResponse;
import sportshop.dto.product.VariantResponse;

import java.math.BigDecimal;

final class ProductServletHelper {
    private ProductServletHelper() {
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

    // Chuẩn hóa đường dẫn ảnh để đổi context Tomcat vẫn tải được ảnh.
    static String resolveImageUrl(String contextPath, String imageUrl) {
        if (isBlank(imageUrl)) {
            return null;
        }
        String url = imageUrl.trim();
        if (url.startsWith("http://") || url.startsWith("https://")) {
            return url;
        }
        String ctx = contextPath == null ? "" : contextPath;
        if (!ctx.isEmpty() && (url.equals(ctx) || url.startsWith(ctx + "/"))) {
            return url;
        }
        if (url.startsWith("/")) {
            return ctx + url;
        }
        return ctx + "/" + url;
    }

    // Ưu tiên ảnh đại diện (thumbnail = true), nếu không có thì lấy ảnh đầu tiên hợp lệ.
    static String pickMainImageUrl(String contextPath, ProductDetailResponse product) {
        if (product == null) {
            return null;
        }
        if (product.images() != null) {
            for (ProductImageResponse img : product.images()) {
                if (img.thumbnail() && !isBlank(img.imageUrl())) {
                    return resolveImageUrl(contextPath, img.imageUrl());
                }
            }
            for (ProductImageResponse img : product.images()) {
                if (!isBlank(img.imageUrl())) {
                    return resolveImageUrl(contextPath, img.imageUrl());
                }
            }
        }
        if (product.variants() != null) {
            for (VariantResponse v : product.variants()) {
                if (!isBlank(v.imageUrl())) {
                    return resolveImageUrl(contextPath, v.imageUrl());
                }
            }
        }
        return null;
    }
}
