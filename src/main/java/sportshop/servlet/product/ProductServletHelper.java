package sportshop.servlet.product;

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
}
