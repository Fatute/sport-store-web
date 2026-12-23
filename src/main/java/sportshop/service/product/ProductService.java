package sportshop.service.product;

import sportshop.dao.product.ProductDAO;
import sportshop.dao.product.ProductImageDAO;
import sportshop.dao.product.ProductVariantDAO;
import sportshop.dto.common.PageResponse;
import sportshop.dto.product.BrandResponse;
import sportshop.dto.product.CategoryResponse;
import sportshop.dto.product.ProductCardResponse;
import sportshop.dto.product.ProductDetailResponse;
import sportshop.dto.product.ProductImageResponse;
import sportshop.dto.product.ProductQuery;
import sportshop.dto.product.VariantResponse;
import sportshop.model.product.Brand;
import sportshop.model.product.Category;
import sportshop.model.product.Product;
import sportshop.model.product.ProductImage;
import sportshop.model.product.ProductVariant;
import sportshop.service.admin.InventoryService;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;

public class ProductService {
    public static final int DEFAULT_PAGE = 1;
    public static final int DEFAULT_SIZE = 12;

    private final InventoryService inventoryService = new InventoryService();

    public PageResponse<ProductCardResponse> listProducts(ProductQuery query) {
        return listProducts(query, false);
    }

    public PageResponse<ProductCardResponse> listProducts(ProductQuery query, boolean availableOnly) {
        int page = normalizePage(query);
        int size = normalizeSize(query);
        validatePriceRange(query);

        Double minPrice = toDoubleOrNull(query != null ? query.minPrice() : null);
        Double maxPrice = toDoubleOrNull(query != null ? query.maxPrice() : null);
        String keyword = query != null ? query.keyword() : null;
        String category = query != null ? query.category() : null;
        String brand = query != null ? query.brand() : null;
        String sort = query != null ? query.sort() : null;

        List<String> allowedProductIds = null;
        if (availableOnly) {
            allowedProductIds = ProductDAO.findAvailableProductIds();
            if (allowedProductIds.isEmpty()) {
                return new PageResponse<>(List.of(), page, size, 0);
            }
        }

        long total = ProductDAO.countByFilter(true, keyword, category, brand, minPrice, maxPrice, allowedProductIds);
        if (total == 0) {
            return new PageResponse<>(List.of(), page, size, 0);
        }

        List<Product> products = ProductDAO.findByFilter(
                true, keyword, category, brand, minPrice, maxPrice, allowedProductIds, sort, page, size);
        if (products.isEmpty()) {
            return new PageResponse<>(List.of(), page, size, total);
        }

        return new PageResponse<>(toProductCards(products), page, size, total);
    }

    // Trả về danh sách thẻ sản phẩm đang bán theo đúng thứ tự danh sách mã truyền vào (dùng cho Bán chạy thực tế).
    public List<ProductCardResponse> listActiveCardsByIds(List<String> orderedIds) {
        if (orderedIds == null || orderedIds.isEmpty()) {
            return List.of();
        }
        List<Product> activeProducts = ProductDAO.findActiveByIds(orderedIds);
        if (activeProducts.isEmpty()) {
            return List.of();
        }
        Map<String, Product> byId = new HashMap<>();
        for (Product p : activeProducts) {
            byId.put(p.getProductId(), p);
        }
        List<Product> ordered = new ArrayList<>();
        for (String id : orderedIds) {
            Product p = byId.get(id);
            if (p != null) {
                ordered.add(p);
            }
        }
        return toProductCards(ordered);
    }

    // Ưu tiên sản phẩm đang bán thuộc thương hiệu hoặc danh mục khớp sở thích của khách hàng.
    public List<ProductCardResponse> listRecommendedProducts(List<String> brandIds,
                                                             List<String> categoryIds,
                                                             int limit) {
        if (limit <= 0) {
            return List.of();
        }
        Set<String> favBrands = new HashSet<>();
        if (brandIds != null) {
            for (String b : brandIds) {
                if (b != null && !b.isBlank()) {
                    favBrands.add(b.trim().toLowerCase());
                }
            }
        }
        Set<String> favCategories = new HashSet<>();
        if (categoryIds != null) {
            for (String c : categoryIds) {
                if (c != null && !c.isBlank()) {
                    favCategories.add(c.trim().toLowerCase());
                }
            }
        }
        if (favBrands.isEmpty() && favCategories.isEmpty()) {
            return List.of();
        }

        List<Product> allActive = ProductDAO.findActiveWithCategoryAndBrand();
        List<Product> bothMatch = new ArrayList<>();
        List<Product> brandMatch = new ArrayList<>();
        List<Product> categoryMatch = new ArrayList<>();

        for (Product p : allActive) {
            boolean matchesBrand = p.getBrand() != null
                    && p.getBrand().getBrandId() != null
                    && favBrands.contains(p.getBrand().getBrandId().trim().toLowerCase());
            boolean matchesCategory = p.getCategory() != null
                    && p.getCategory().getCategoryId() != null
                    && favCategories.contains(p.getCategory().getCategoryId().trim().toLowerCase());

            if (matchesBrand && matchesCategory) {
                bothMatch.add(p);
            } else if (matchesBrand) {
                brandMatch.add(p);
            } else if (matchesCategory) {
                categoryMatch.add(p);
            }
        }

        List<Product> prioritized = new ArrayList<>();
        prioritized.addAll(bothMatch);
        prioritized.addAll(brandMatch);
        prioritized.addAll(categoryMatch);
        if (prioritized.size() > limit) {
            prioritized = prioritized.subList(0, limit);
        }
        return toProductCards(prioritized);
    }

    private List<ProductCardResponse> toProductCards(List<Product> products) {
        if (products == null || products.isEmpty()) {
            return List.of();
        }
        Map<String, List<ProductImage>> imagesByProduct =
                groupImagesByProduct(ProductImageDAO.findByProductIdsWithVariant(extractProductIds(products)));

        List<ProductCardResponse> items = new ArrayList<>(products.size());
        for (Product p : products) {
            items.add(new ProductCardResponse(
                    p.getProductId(),
                    p.getProductName(),
                    toMoney(p.getBasePrice()),
                    pickImageUrl(imagesByProduct.getOrDefault(p.getProductId(), List.of()))
            ));
        }
        return items;
    }

    PageResponse<ProductDetailResponse> listProductDetails(ProductQuery query, boolean activeOnly) {
        int page = normalizePage(query);
        int size = normalizeSize(query);
        validatePriceRange(query);

        Double minPrice = toDoubleOrNull(query != null ? query.minPrice() : null);
        Double maxPrice = toDoubleOrNull(query != null ? query.maxPrice() : null);
        String keyword = query != null ? query.keyword() : null;
        String category = query != null ? query.category() : null;
        String brand = query != null ? query.brand() : null;
        String sort = query != null ? query.sort() : null;

        long total = ProductDAO.countByFilter(activeOnly, keyword, category, brand, minPrice, maxPrice);
        if (total == 0) {
            return new PageResponse<>(List.of(), page, size, 0);
        }

        List<Product> products = ProductDAO.findByFilter(
                activeOnly, keyword, category, brand, minPrice, maxPrice, sort, page, size);
        if (products.isEmpty()) {
            return new PageResponse<>(List.of(), page, size, total);
        }

        List<String> productIds = extractProductIds(products);
        Map<String, List<ProductVariant>> variantsByProduct =
                groupVariantsByProduct(ProductVariantDAO.findByProductIds(productIds));
        Map<String, List<ProductImage>> imagesByProduct =
                groupImagesByProduct(ProductImageDAO.findByProductIdsWithVariant(productIds));

        List<ProductDetailResponse> items = new ArrayList<>(products.size());
        for (Product p : products) {
            String pid = p.getProductId();
            items.add(toProductDetailResponse(
                    p,
                    variantsByProduct.getOrDefault(pid, List.of()),
                    imagesByProduct.getOrDefault(pid, List.of())
            ));
        }
        return new PageResponse<>(items, page, size, total);
    }

    public ProductDetailResponse getProductDetail(String productId) {
        String id = normalizeRequired(productId, "Mã sản phẩm không hợp lệ");
        return loadProductDetail(id, true);
    }

    public VariantResponse getVariant(String variantId) {
        String id = normalizeRequired(variantId, "Mã biến thể không hợp lệ");
        ProductVariant v = ProductVariantDAO.findDetailById(id);
        if (v == null) {
            throw new NoSuchElementException("Không tìm thấy biến thể: " + id);
        }
        Product p = v.getProduct();
        String productId = p != null ? p.getProductId() : null;
        boolean active = p != null && p.isActive();

        String imageUrl = pickImageUrl(ProductImageDAO.findByVariantId(id));
        if (imageUrl == null && productId != null) {
            imageUrl = pickImageUrl(ProductImageDAO.findByProductId(productId));
        }

        return new VariantResponse(
                v.getVariantId(),
                productId,
                v.getSku(),
                v.getSize(),
                v.getColor(),
                toMoney(v.getPrice()),
                active,
                inventoryService.getStock(v.getVariantId()),
                imageUrl
        );
    }

    ProductDetailResponse loadProductDetail(String productId, boolean activeOnly) {
        Product p = ProductDAO.findProductDetail(productId);
        if (p == null) {
            throw new NoSuchElementException("Không tìm thấy sản phẩm: " + productId);
        }
        if (activeOnly && !p.isActive()) {
            throw new NoSuchElementException("Sản phẩm đã ngừng bán: " + productId);
        }
        List<ProductVariant> variants = ProductVariantDAO.findByProductId(productId);
        List<ProductImage> images = ProductImageDAO.findByProductIdWithVariant(productId);
        return toProductDetailResponse(p, variants, images);
    }

    private ProductDetailResponse toProductDetailResponse(Product p,
                                                          List<ProductVariant> variants,
                                                          List<ProductImage> images) {
        Map<String, List<ProductImage>> imagesByVariant = new HashMap<>();
        List<ProductImageResponse> imageResponses = new ArrayList<>(images.size());
        for (ProductImage img : images) {
            String variantId = img.getVariant() != null ? img.getVariant().getVariantId() : null;
            imageResponses.add(new ProductImageResponse(
                    img.getImageId(),
                    variantId,
                    img.getImageUrl(),
                    img.isThumbnail()
            ));
            if (variantId != null) {
                imagesByVariant.computeIfAbsent(variantId, k -> new ArrayList<>()).add(img);
            }
        }

        String fallbackImage = pickImageUrl(images);
        List<VariantResponse> variantResponses = new ArrayList<>(variants.size());
        for (ProductVariant v : variants) {
            String imageUrl = pickImageUrl(imagesByVariant.getOrDefault(v.getVariantId(), List.of()));
            if (imageUrl == null) {
                imageUrl = fallbackImage;
            }
            variantResponses.add(new VariantResponse(
                    v.getVariantId(),
                    p.getProductId(),
                    v.getSku(),
                    v.getSize(),
                    v.getColor(),
                    toMoney(v.getPrice()),
                    p.isActive(),
                    inventoryService.getStock(v.getVariantId()),
                    imageUrl
            ));
        }

        return new ProductDetailResponse(
                p.getProductId(),
                p.getProductName(),
                p.getGender(),
                toBrandResponse(p.getBrand()),
                toCategoryResponse(p.getCategory()),
                toMoney(p.getBasePrice()),
                p.isActive(),
                variantResponses,
                imageResponses
        );
    }

    private static void validatePriceRange(ProductQuery query) {
        if (query == null) {
            return;
        }
        BigDecimal minPrice = query.minPrice();
        BigDecimal maxPrice = query.maxPrice();
        if (minPrice != null && minPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Giá tối thiểu không được âm");
        }
        if (maxPrice != null && maxPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Giá tối đa không được âm");
        }
        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            throw new IllegalArgumentException("Giá tối thiểu không được lớn hơn giá tối đa");
        }
    }

    private static List<String> extractProductIds(List<Product> products) {
        List<String> ids = new ArrayList<>(products.size());
        for (Product p : products) {
            ids.add(p.getProductId());
        }
        return ids;
    }

    private static Map<String, List<ProductImage>> groupImagesByProduct(List<ProductImage> images) {
        Map<String, List<ProductImage>> map = new HashMap<>();
        for (ProductImage img : images) {
            map.computeIfAbsent(img.getProductId(), k -> new ArrayList<>()).add(img);
        }
        return map;
    }

    private static Map<String, List<ProductVariant>> groupVariantsByProduct(List<ProductVariant> variants) {
        Map<String, List<ProductVariant>> map = new HashMap<>();
        for (ProductVariant v : variants) {
            if (v.getProduct() != null) {
                map.computeIfAbsent(v.getProduct().getProductId(), k -> new ArrayList<>()).add(v);
            }
        }
        return map;
    }

    static CategoryResponse toCategoryResponse(Category c) {
        if (c == null) {
            return null;
        }
        return new CategoryResponse(c.getCategoryId(), c.getParentId(), c.getCategoryName(), c.getSlug());
    }

    static BrandResponse toBrandResponse(Brand b) {
        if (b == null) {
            return null;
        }
        return new BrandResponse(b.getBrandId(), b.getBrandName(), b.getLogoUrl());
    }

    static BigDecimal toMoney(Double value) {
        return value == null ? BigDecimal.ZERO : toMoney(value.doubleValue());
    }

    static BigDecimal toMoney(double value) {
        BigDecimal bd = BigDecimal.valueOf(value).stripTrailingZeros();
        return bd.scale() < 0 ? bd.setScale(0) : bd;
    }

    static Double toDoubleOrNull(BigDecimal value) {
        return value == null ? null : value.doubleValue();
    }

    static String pickImageUrl(List<ProductImage> images) {
        if (images == null || images.isEmpty()) {
            return null;
        }
        return images.stream()
                .min(Comparator.comparing(ProductImage::isThumbnail).reversed()
                        .thenComparing(ProductImage::getImageId, Comparator.nullsLast(String::compareTo)))
                .map(ProductImage::getImageUrl)
                .orElse(null);
    }

    static int normalizePage(ProductQuery query) {
        return (query == null || query.page() < 1) ? DEFAULT_PAGE : query.page();
    }

    static int normalizeSize(ProductQuery query) {
        return (query == null || query.size() <= 0) ? DEFAULT_SIZE : query.size();
    }

    static String normalizeRequired(String value, String message) {
        String trimmed = trimToNull(value);
        if (trimmed == null) {
            throw new IllegalArgumentException(message);
        }
        return trimmed;
    }

    static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
