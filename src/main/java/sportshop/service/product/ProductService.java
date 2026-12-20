package sportshop.service.product;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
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
import sportshop.util.DBUtil;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ProductService {
    public static final int DEFAULT_PAGE = 1;
    public static final int DEFAULT_SIZE = 12;
    public static final int MAX_SIZE = 100;

    private final InventoryService inventoryService;

    public ProductService() {
        this(new InventoryService());
    }

    public ProductService(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    public PageResponse<ProductCardResponse> listProducts(ProductQuery query) {
        int page = normalizePage(query);
        int size = normalizeSize(query);
        FilterSpec filter = buildFilter(query, true);

        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            long total = countProducts(em, filter);
            if (total == 0) {
                return new PageResponse<>(List.of(), page, size, 0);
            }

            List<Product> products = fetchProducts(em, filter, page, size);
            if (products.isEmpty()) {
                return new PageResponse<>(List.of(), page, size, total);
            }

            List<String> productIds = extractProductIds(products);
            Map<String, List<ProductImage>> imagesByProduct = loadImagesByProducts(em, productIds);

            List<ProductCardResponse> items = new ArrayList<>(products.size());
            for (Product p : products) {
                String pid = p.getProductId();
                items.add(new ProductCardResponse(
                        pid,
                        p.getProductName(),
                        toMoney(p.getBasePrice()),
                        pickImageUrl(imagesByProduct.getOrDefault(pid, List.of()))
                ));
            }
            return new PageResponse<>(items, page, size, total);
        }
    }

    PageResponse<ProductDetailResponse> listProductDetails(ProductQuery query, boolean activeOnly) {
        int page = normalizePage(query);
        int size = normalizeSize(query);
        FilterSpec filter = buildFilter(query, activeOnly);

        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            long total = countProducts(em, filter);
            if (total == 0) {
                return new PageResponse<>(List.of(), page, size, 0);
            }

            List<Product> products = fetchProducts(em, filter, page, size);
            if (products.isEmpty()) {
                return new PageResponse<>(List.of(), page, size, total);
            }

            List<String> productIds = extractProductIds(products);
            Map<String, List<ProductVariant>> variantsByProduct = loadVariantsByProducts(em, productIds);
            Map<String, List<ProductImage>> imagesByProduct = loadImagesByProducts(em, productIds);

            List<ProductDetailResponse> items = new ArrayList<>(products.size());
            for (Product p : products) {
                String pid = p.getProductId();
                items.add(assembleProductDetail(
                        p,
                        variantsByProduct.getOrDefault(pid, List.of()),
                        imagesByProduct.getOrDefault(pid, List.of())
                ));
            }
            return new PageResponse<>(items, page, size, total);
        }
    }

    public ProductDetailResponse getProductDetail(String productId) {
        String id = normalizeRequired(productId, "INVALID_PRODUCT_ID", "Mã sản phẩm không hợp lệ");
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            return buildProductDetail(em, id, true);
        }
    }

    public VariantResponse getVariant(String variantId) {
        String id = normalizeRequired(variantId, "INVALID_VARIANT_ID", "Mã biến thể không hợp lệ");
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            List<ProductVariant> list = em.createQuery(
                            "SELECT v FROM ProductVariant v " +
                                    "LEFT JOIN FETCH v.product " +
                                    "WHERE v.variantId = :id", ProductVariant.class)
                    .setParameter("id", id)
                    .getResultList();
            if (list.isEmpty()) {
                throw ProductServiceException.notFound("VARIANT_NOT_FOUND", "Không tìm thấy biến thể: " + id);
            }
            ProductVariant v = list.get(0);
            Product p = v.getProduct();
            String productId = p != null ? p.getProductId() : null;
            boolean active = p != null && p.isActive();

            List<ProductImage> variantImages = em.createQuery(
                            "SELECT i FROM ProductImage i WHERE i.variant.variantId = :variantId ORDER BY i.imageId",
                            ProductImage.class)
                    .setParameter("variantId", id)
                    .getResultList();
            String imageUrl = pickImageUrl(variantImages);
            if (imageUrl == null && productId != null) {
                List<ProductImage> productImages = em.createQuery(
                                "SELECT i FROM ProductImage i WHERE i.productId = :productId ORDER BY i.imageId",
                                ProductImage.class)
                        .setParameter("productId", productId)
                        .getResultList();
                imageUrl = pickImageUrl(productImages);
            }

            return new VariantResponse(
                    v.getVariantId(),
                    productId,
                    v.getSku(),
                    v.getSize(),
                    v.getColor(),
                    toMoney(v.getPrice()),
                    active,
                    resolveStock(v.getVariantId()),
                    imageUrl
            );
        }
    }

    ProductDetailResponse buildProductDetail(EntityManager em, String productId, boolean activeOnly) {
        List<Product> list = em.createQuery(
                        "SELECT DISTINCT p FROM Product p " +
                                "LEFT JOIN FETCH p.category " +
                                "LEFT JOIN FETCH p.brand " +
                                "WHERE p.productId = :id", Product.class)
                .setParameter("id", productId)
                .getResultList();

        if (list.isEmpty()) {
            throw ProductServiceException.notFound("PRODUCT_NOT_FOUND", "Không tìm thấy sản phẩm: " + productId);
        }

        Product p = list.get(0);
        if (activeOnly && !p.isActive()) {
            throw ProductServiceException.notFound("PRODUCT_NOT_FOUND", "Sản phẩm đã ngừng bán: " + productId);
        }

        List<ProductVariant> variants = em.createQuery(
                        "SELECT v FROM ProductVariant v WHERE v.product.productId = :id ORDER BY v.variantId",
                        ProductVariant.class)
                .setParameter("id", productId)
                .getResultList();

        // Đọc toàn bộ ảnh trước khi đóng EntityManager
        List<ProductImage> images = em.createQuery(
                        "SELECT i FROM ProductImage i " +
                                "LEFT JOIN FETCH i.variant " +
                                "WHERE i.productId = :id ORDER BY i.imageId",
                        ProductImage.class)
                .setParameter("id", productId)
                .getResultList();

        return assembleProductDetail(p, variants, images);
    }

    private ProductDetailResponse assembleProductDetail(Product p,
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

        String fallbackProductImage = pickImageUrl(images);
        List<VariantResponse> variantResponses = new ArrayList<>(variants.size());
        for (ProductVariant v : variants) {
            String imageUrl = pickImageUrl(imagesByVariant.getOrDefault(v.getVariantId(), List.of()));
            if (imageUrl == null) {
                imageUrl = fallbackProductImage;
            }
            variantResponses.add(new VariantResponse(
                    v.getVariantId(),
                    p.getProductId(),
                    v.getSku(),
                    v.getSize(),
                    v.getColor(),
                    toMoney(v.getPrice()),
                    p.isActive(),
                    resolveStock(v.getVariantId()),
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

    protected long resolveStock(String variantId) {
        if (variantId == null || variantId.isBlank()) {
            return 0L;
        }
        return inventoryService.getStock(variantId);
    }

    private FilterSpec buildFilter(ProductQuery query, boolean activeOnly) {
        BigDecimal minPrice = query != null ? query.minPrice() : null;
        BigDecimal maxPrice = query != null ? query.maxPrice() : null;
        if (minPrice != null && minPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw ProductServiceException.badRequest("INVALID_PRICE", "Giá tối thiểu không được âm");
        }
        if (maxPrice != null && maxPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw ProductServiceException.badRequest("INVALID_PRICE", "Giá tối đa không được âm");
        }
        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            throw ProductServiceException.badRequest("INVALID_PRICE_RANGE", "Giá tối thiểu không được lớn hơn giá tối đa");
        }

        StringBuilder where = new StringBuilder(" WHERE 1 = 1");
        Map<String, Object> params = new LinkedHashMap<>();

        if (activeOnly) {
            where.append(" AND p.active = true");
        }

        if (query != null) {
            String keyword = trimToNull(query.keyword());
            if (keyword != null) {
                where.append(" AND (LOWER(p.productName) LIKE :keyword OR LOWER(p.productId) LIKE :keyword)");
                params.put("keyword", "%" + keyword.toLowerCase(Locale.ROOT) + "%");
            }

            // Dùng categoryId và brandId làm giá trị của category và brand theo quy ước TV02
            String categoryId = trimToNull(query.category());
            if (categoryId != null) {
                where.append(" AND p.category.categoryId = :categoryId");
                params.put("categoryId", categoryId);
            }

            String brandId = trimToNull(query.brand());
            if (brandId != null) {
                where.append(" AND p.brand.brandId = :brandId");
                params.put("brandId", brandId);
            }
        }

        if (minPrice != null) {
            where.append(" AND p.basePrice >= :minPrice");
            params.put("minPrice", minPrice.doubleValue());
        }

        if (maxPrice != null) {
            where.append(" AND p.basePrice <= :maxPrice");
            params.put("maxPrice", maxPrice.doubleValue());
        }

        String orderBy = resolveOrderBy(query != null ? query.sort() : null);
        return new FilterSpec(where.toString(), orderBy, params);
    }

    private static long countProducts(EntityManager em, FilterSpec filter) {
        TypedQuery<Long> countQuery = em.createQuery(
                "SELECT COUNT(p) FROM Product p" + filter.where(), Long.class);
        filter.params().forEach(countQuery::setParameter);
        return countQuery.getSingleResult();
    }

    private static List<Product> fetchProducts(EntityManager em, FilterSpec filter, int page, int size) {
        TypedQuery<Product> dataQuery = em.createQuery(
                "SELECT p FROM Product p " +
                        "LEFT JOIN FETCH p.category " +
                        "LEFT JOIN FETCH p.brand " +
                        filter.where() + " " + filter.orderBy(),
                Product.class);
        filter.params().forEach(dataQuery::setParameter);
        dataQuery.setFirstResult((page - 1) * size);
        dataQuery.setMaxResults(size);
        return dataQuery.getResultList();
    }

    private static List<String> extractProductIds(List<Product> products) {
        List<String> ids = new ArrayList<>(products.size());
        for (Product p : products) {
            ids.add(p.getProductId());
        }
        return ids;
    }

    private static String resolveOrderBy(String sort) {
        if (sort == null) {
            return "ORDER BY p.productId ASC";
        }
        return switch (sort.trim()) {
            case "priceAsc" -> "ORDER BY p.basePrice ASC, p.productId ASC";
            case "priceDesc" -> "ORDER BY p.basePrice DESC, p.productId ASC";
            default -> "ORDER BY p.productId ASC";
        };
    }

    private static Map<String, List<ProductImage>> loadImagesByProducts(EntityManager em, List<String> productIds) {
        List<ProductImage> images = em.createQuery(
                        "SELECT i FROM ProductImage i " +
                                "LEFT JOIN FETCH i.variant " +
                                "WHERE i.productId IN :ids ORDER BY i.imageId",
                        ProductImage.class)
                .setParameter("ids", productIds)
                .getResultList();
        Map<String, List<ProductImage>> map = new HashMap<>();
        for (ProductImage img : images) {
            map.computeIfAbsent(img.getProductId(), k -> new ArrayList<>()).add(img);
        }
        return map;
    }

    private static Map<String, List<ProductVariant>> loadVariantsByProducts(EntityManager em, List<String> productIds) {
        List<ProductVariant> variants = em.createQuery(
                        "SELECT v FROM ProductVariant v " +
                                "LEFT JOIN FETCH v.product " +
                                "WHERE v.product.productId IN :ids ORDER BY v.variantId",
                        ProductVariant.class)
                .setParameter("ids", productIds)
                .getResultList();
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
        if (query == null || query.size() <= 0) {
            return DEFAULT_SIZE;
        }
        return Math.min(query.size(), MAX_SIZE);
    }

    static String normalizeRequired(String value, String code, String message) {
        String trimmed = trimToNull(value);
        if (trimmed == null) {
            throw ProductServiceException.badRequest(code, message);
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

    private record FilterSpec(String where, String orderBy, Map<String, Object> params) {}
}
