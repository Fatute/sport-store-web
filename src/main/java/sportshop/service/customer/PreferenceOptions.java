package sportshop.service.customer;

import sportshop.dto.product.BrandResponse;
import sportshop.dto.product.CategoryResponse;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Tiện ích dùng chung giữa PreferencesServlet và HomeServlet:
 * chuẩn hóa mã sở thích (hỗ trợ cả dữ liệu cũ) và đối chiếu bộ môn với danh mục.
 */
public final class PreferenceOptions {
    public static final List<String> VALID_SPORTS = List.of(
            "running",
            "training",
            "basketball",
            "football",
            "badminton",
            "cycling",
            "pickleball"
    );

    private PreferenceOptions() {
    }

    public static boolean isValidSportCode(String raw) {
        if (raw == null || raw.isBlank()) {
            return false;
        }
        return VALID_SPORTS.contains(raw.trim().toLowerCase(Locale.ROOT));
    }

    /**
     * Đổi mã hoặc tên tiếng Việt cũ (vd: "Chạy bộ", "Đá banh") sang mã chuẩn.
     */
    public static String normalizeSportCode(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String value = raw.trim().toLowerCase(Locale.ROOT);
        return switch (value) {
            case "running", "chạy bộ", "chay bo" -> "running";
            case "training", "tập luyện", "tap luyen", "gym" -> "training";
            case "basketball", "bóng rổ", "bong ro" -> "basketball";
            case "football", "đá banh", "da banh", "bóng đá", "bong da", "soccer" -> "football";
            case "badminton", "cầu lông", "cau long" -> "badminton";
            case "cycling", "đạp xe", "dap xe" -> "cycling";
            case "pickleball" -> "pickleball";
            default -> null;
        };
    }

    /**
     * Chuẩn hóa danh sách bộ môn đã lưu trong DB sang mã chuẩn, loại trùng.
     */
    public static List<String> normalizeStoredSports(List<String> rawSports) {
        if (rawSports == null || rawSports.isEmpty()) {
            return List.of();
        }
        Set<String> result = new LinkedHashSet<>();
        for (String sport : rawSports) {
            String code = normalizeSportCode(sport);
            if (code != null) {
                result.add(code);
            }
        }
        return new ArrayList<>(result);
    }

    /**
     * Tra brandId thật từ dữ liệu gửi lên form (chỉ chấp nhận brandId có trong DB).
     */
    public static String findBrandId(String rawBrandId, List<BrandResponse> brands) {
        if (rawBrandId == null || rawBrandId.isBlank() || brands == null) {
            return null;
        }
        String value = rawBrandId.trim();
        for (BrandResponse brand : brands) {
            if (brand.brandId() != null && value.equalsIgnoreCase(brand.brandId().trim())) {
                return brand.brandId();
            }
        }
        return null;
    }

    /**
     * Chuẩn hóa danh sách thương hiệu đã lưu trong DB sang brandId thật
     * (hỗ trợ cả dữ liệu cũ lưu tên hãng như "Adidas", "Nike").
     */
    public static List<String> normalizeStoredBrands(List<String> rawBrands, List<BrandResponse> brands) {
        if (rawBrands == null || rawBrands.isEmpty() || brands == null || brands.isEmpty()) {
            return List.of();
        }
        Set<String> result = new LinkedHashSet<>();
        for (String raw : rawBrands) {
            if (raw == null || raw.isBlank()) {
                continue;
            }
            String value = raw.trim();
            for (BrandResponse brand : brands) {
                boolean matchId = brand.brandId() != null && value.equalsIgnoreCase(brand.brandId().trim());
                boolean matchName = brand.brandName() != null && value.equalsIgnoreCase(brand.brandName().trim());
                if (matchId || matchName) {
                    result.add(brand.brandId());
                    break;
                }
            }
        }
        return new ArrayList<>(result);
    }

    /**
     * Đối chiếu danh sách bộ môn đã chọn với danh mục hiện có trong DB.
     */
    public static List<String> matchCategoriesForSports(List<String> sports, List<CategoryResponse> categories) {
        if (sports == null || sports.isEmpty() || categories == null || categories.isEmpty()) {
            return List.of();
        }
        List<String> matchedIds = new ArrayList<>();
        for (CategoryResponse category : categories) {
            String id = lower(category.categoryId());
            String slug = lower(category.slug());
            String name = lower(category.categoryName());

            for (String sport : sports) {
                if (sport == null || sport.isBlank()) {
                    continue;
                }
                String normalized = normalizeSportCode(sport);
                String code = normalized != null ? normalized : lower(sport);
                if (matchesSport(code, id, slug, name)) {
                    matchedIds.add(category.categoryId());
                    break;
                }
            }
        }
        return matchedIds;
    }

    private static boolean matchesSport(String sportCode, String categoryId, String slug, String name) {
        if (sportCode.equals(categoryId) || sportCode.equals(slug)) {
            return true;
        }
        return switch (sportCode) {
            case "running" -> containsAny(slug, "chay", "run", "giay")
                    || containsAny(name, "chạy", "running", "giày");
            case "training" -> containsAny(slug, "tap", "gym", "train", "quan-ao", "ao")
                    || containsAny(name, "tập", "gym", "training", "quần áo", "áo");
            case "basketball" -> containsAny(slug, "bong-ro", "basket", "court")
                    || containsAny(name, "bóng rổ", "basketball");
            case "football" -> containsAny(slug, "da-banh", "bong-da", "football", "soccer")
                    || containsAny(name, "đá banh", "bóng đá", "football");
            case "badminton" -> containsAny(slug, "cau-long", "badminton", "vot")
                    || containsAny(name, "cầu lông", "badminton", "vợt");
            case "cycling" -> containsAny(slug, "dap-xe", "cycl", "bike")
                    || containsAny(name, "đạp xe", "cycling");
            case "pickleball" -> containsAny(slug, "pickleball")
                    || containsAny(name, "pickleball");
            default -> (!slug.isEmpty() && slug.contains(sportCode))
                    || (!name.isEmpty() && name.contains(sportCode));
        };
    }

    private static boolean containsAny(String text, String... keywords) {
        if (text == null || text.isEmpty()) {
            return false;
        }
        for (String keyword : keywords) {
            if (text.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    private static String lower(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }
}
