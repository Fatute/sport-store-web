package sportshop.service.order;

import java.math.BigDecimal;
import java.util.Locale;

public final class VietQr {
    public static final String METHOD = "VIETQR";
    private static final String BANK = setting("VIETQR_BANK_ID");
    private static final String ACCOUNT = setting("VIETQR_ACCOUNT_NO");
    private static final String NAME = setting("VIETQR_ACCOUNT_NAME");

    private VietQr() {}

    private static String setting(String key) {
        String value = System.getenv(key);
        return value == null ? "" : value.trim();
    }

    public static boolean enabled() {
        return BANK.matches("[A-Za-z0-9]{2,30}") && ACCOUNT.matches("[A-Za-z0-9]{1,19}") && !NAME.isBlank();
    }

    public static String amount(BigDecimal total) {
        if (total == null || total.signum() <= 0 || total.stripTrailingZeros().scale() > 0
                || total.compareTo(new BigDecimal("9999999999999")) > 0) {
            throw new IllegalArgumentException("Số tiền không phù hợp với VietQR. Vui lòng chọn COD.");
        }
        return total.toBigIntegerExact().toString();
    }

    public static String reference(String orderId) {
        return "NS" + orderId.replace("-", "").toUpperCase(Locale.ROOT);
    }

    public static String image(String orderId, BigDecimal total) {
        if (!enabled()) throw new IllegalStateException("Chưa cấu hình VietQR");
        return "https://img.vietqr.io/image/" + BANK + "-" + ACCOUNT
                + "-qr_only.svg?amount=" + amount(total) + "&addInfo=" + reference(orderId);
    }

    public static String bank() { return BANK; }
    public static String account() { return ACCOUNT; }
    public static String name() { return NAME; }
}
