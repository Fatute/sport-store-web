package sportshop.service.order;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URISyntaxException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class VietQr {
    public static final String METHOD = "VIETQR";
    private static final Set<String> KEYS = Set.of("VIETQR_BANK_ID", "VIETQR_ACCOUNT_NO", "VIETQR_ACCOUNT_NAME");
    private static final String BANK;
    private static final String ACCOUNT;
    private static final String NAME;

    static {
        // Không ghép số tài khoản từ một nguồn với ngân hàng từ nguồn khác.
        Map<String, String> settings = KEYS.stream().anyMatch(key -> System.getenv(key) != null)
                ? System.getenv() : localSettings();
        BANK = setting(settings, "VIETQR_BANK_ID");
        ACCOUNT = setting(settings, "VIETQR_ACCOUNT_NO");
        NAME = setting(settings, "VIETQR_ACCOUNT_NAME");
    }

    private VietQr() {}

    private static String setting(Map<String, String> settings, String key) {
        String value = settings.getOrDefault(key, "").trim();
        if (value.length() >= 2 && value.startsWith("\"") && value.endsWith("\"")) {
            return value.substring(1, value.length() - 1).trim();
        }
        return value;
    }

    // IntelliJ chạy Tomcat từ target/<tên ứng dụng>/WEB-INF/classes.
    // Chỉ đọc .env ở gốc dự án Maven, không đóng gói file này vào WAR.
    private static Map<String, String> localSettings() {
        try {
            var source = VietQr.class.getProtectionDomain().getCodeSource();
            if (source == null || !"file".equals(source.getLocation().getProtocol())) return Map.of();
            Path classes = Path.of(source.getLocation().toURI());
            Path target = classes.endsWith(Path.of("WEB-INF", "classes"))
                    ? classes.resolve("../../..").normalize() : classes.resolve("..").normalize();
            if (!target.endsWith("target") || !Files.isRegularFile(target.resolve("../pom.xml"))) return Map.of();
            Path env = target.resolve("../.env");
            if (!Files.isRegularFile(env)) return Map.of();
            Map<String, String> result = new HashMap<>();
            for (String line : Files.readAllLines(env, StandardCharsets.UTF_8)) {
                int separator = line.indexOf('=');
                if (separator < 1) continue;
                String key = line.substring(0, separator).trim();
                if (KEYS.contains(key)) result.put(key, line.substring(separator + 1));
            }
            return result;
        } catch (IOException | URISyntaxException e) {
            System.getLogger(VietQr.class.getName()).log(System.Logger.Level.WARNING,
                    "Không đọc được cấu hình VietQR cục bộ.");
            return Map.of();
        }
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

        String description = URLEncoder.encode(reference(orderId), StandardCharsets.UTF_8);
        String accountName = URLEncoder.encode(NAME, StandardCharsets.UTF_8);

        return "https://img.vietqr.io/image/" + BANK
                + "-" + ACCOUNT + "-compact2.svg"
                + "?amount=" + amount(total)
                + "&addInfo=" + description
                + "&accountName=" + accountName;
    }

    public static String bank() { return BANK; }
    public static String account() { return ACCOUNT; }
    public static String name() { return NAME; }
}
