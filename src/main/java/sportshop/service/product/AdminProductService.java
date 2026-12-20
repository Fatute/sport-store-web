package sportshop.service.product;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import sportshop.dto.common.PageResponse;
import sportshop.dto.product.ProductDetailResponse;
import sportshop.dto.product.ProductImageRequest;
import sportshop.dto.product.ProductQuery;
import sportshop.dto.product.ProductRequest;
import sportshop.dto.product.VariantRequest;
import sportshop.model.product.Brand;
import sportshop.model.product.Category;
import sportshop.model.product.Product;
import sportshop.model.product.ProductImage;
import sportshop.model.product.ProductVariant;
import sportshop.util.DBUtil;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static sportshop.service.product.ProductService.normalizeRequired;
import static sportshop.service.product.ProductService.trimToNull;

public class AdminProductService {
    private final ProductService productService;

    public AdminProductService() {
        this(new ProductService());
    }

    public AdminProductService(ProductService productService) {
        this.productService = productService;
    }

    public PageResponse<ProductDetailResponse> list(ProductQuery query) {
        return productService.listProductDetails(query, false);
    }

    public ProductDetailResponse get(String productId) {
        String id = normalizeRequired(productId, "INVALID_PRODUCT_ID", "Mã sản phẩm không hợp lệ");
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            return productService.buildProductDetail(em, id, false);
        }
    }

    public ProductDetailResponse create(ProductRequest input) {
        validateBasicInput(input);
        if (input.variants() == null || input.variants().isEmpty()) {
            throw ProductServiceException.badRequest("VARIANTS_REQUIRED", "Sản phẩm cần ít nhất 1 biến thể");
        }
        validateVariantsInput(input.variants());
        validateImagesInput(input.images());

        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            EntityTransaction tx = em.getTransaction();
            tx.begin();
            try {
                String productId = generateId("P-");
                Category category = requireCategory(em, input.categoryId());
                Brand brand = requireBrand(em, input.brandId());

                Product product = new Product();
                product.setProductId(productId);
                product.setProductName(input.productName().trim());
                product.setGender(input.gender() != null ? input.gender().trim() : "");
                product.setBasePrice(input.basePrice().doubleValue());
                product.setActive(true);
                product.setCategory(category);
                product.setBrand(brand);
                em.persist(product);

                // Khi tạo mới, variantId luôn do server sinh và ảnh ghép với biến thể theo SKU
                Map<String, ProductVariant> savedBySku = new HashMap<>();
                for (VariantRequest vi : input.variants()) {
                    String sku = vi.sku().trim();
                    ensureSkuAvailable(em, sku, null);

                    ProductVariant variant = new ProductVariant();
                    variant.setVariantId(generateId("V-"));
                    variant.setProduct(product);
                    variant.setSku(sku);
                    variant.setSize(vi.size().trim());
                    variant.setColor(vi.color().trim());
                    variant.setPrice(vi.price().doubleValue());
                    em.persist(variant);

                    savedBySku.put(sku.toLowerCase(Locale.ROOT), variant);
                }

                if (input.images() != null) {
                    for (ProductImageRequest ii : input.images()) {
                        ProductImage img = new ProductImage();
                        img.setImageId(generateId("IMG-"));
                        img.setProductId(productId);
                        img.setImageUrl(ii.imageUrl().trim());
                        img.setThumbnail(ii.thumbnail());
                        img.setVariant(resolveImageVariantBySku(ii, savedBySku));
                        em.persist(img);
                    }
                }

                em.flush();
                ProductDetailResponse detail = productService.buildProductDetail(em, productId, false);
                tx.commit();
                return detail;
            } catch (RuntimeException e) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw e;
            }
        }
    }

    public ProductDetailResponse update(String productId, ProductRequest input) {
        String id = normalizeRequired(productId, "INVALID_PRODUCT_ID", "Mã sản phẩm không hợp lệ");
        validateBasicInput(input);
        if (input.variants() != null) {
            if (input.variants().isEmpty()) {
                throw ProductServiceException.badRequest("VARIANTS_REQUIRED", "Sản phẩm cần ít nhất 1 biến thể");
            }
            validateVariantsInput(input.variants());
        }
        if (input.images() != null) {
            validateImagesInput(input.images());
        }

        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            EntityTransaction tx = em.getTransaction();
            tx.begin();
            try {
                Product product = em.find(Product.class, id);
                if (product == null) {
                    throw ProductServiceException.notFound("PRODUCT_NOT_FOUND", "Không tìm thấy sản phẩm: " + id);
                }

                Category category = requireCategory(em, input.categoryId());
                Brand brand = requireBrand(em, input.brandId());

                product.setProductName(input.productName().trim());
                if (input.gender() != null) {
                    product.setGender(input.gender().trim());
                }
                product.setBasePrice(input.basePrice().doubleValue());
                product.setCategory(category);
                product.setBrand(brand);

                List<ProductVariant> existingVariants = em.createQuery(
                                "SELECT v FROM ProductVariant v WHERE v.product.productId = :id",
                                ProductVariant.class)
                        .setParameter("id", id)
                        .getResultList();

                Map<String, ProductVariant> existingById = new HashMap<>();
                for (ProductVariant ev : existingVariants) {
                    existingById.put(ev.getVariantId(), ev);
                }

                Map<String, ProductVariant> activeBySku = new HashMap<>();
                Set<String> keptVariantIds = new HashSet<>();

                if (input.variants() != null) {
                    Set<String> requestedPairs = new HashSet<>();
                    for (VariantRequest vi : input.variants()) {
                        String sku = vi.sku().trim();
                        String requestedId = trimToNull(vi.variantId());
                        requestedPairs.add(vi.color().trim().toLowerCase(Locale.ROOT) + "|"
                                + vi.size().trim().toLowerCase(Locale.ROOT));

                        if (requestedId != null && existingById.containsKey(requestedId)) {
                            ProductVariant existing = existingById.get(requestedId);
                            ensureSkuAvailable(em, sku, requestedId);
                            existing.setSku(sku);
                            existing.setSize(vi.size().trim());
                            existing.setColor(vi.color().trim());
                            existing.setPrice(vi.price().doubleValue());
                            keptVariantIds.add(requestedId);
                            activeBySku.put(sku.toLowerCase(Locale.ROOT), existing);
                        } else {
                            if (requestedId != null) {
                                throw ProductServiceException.badRequest("INVALID_VARIANT_ID",
                                        "Biến thể không thuộc sản phẩm: " + requestedId);
                            }
                            ensureSkuAvailable(em, sku, null);
                            ProductVariant created = new ProductVariant();
                            created.setVariantId(generateId("V-"));
                            created.setProduct(product);
                            created.setSku(sku);
                            created.setSize(vi.size().trim());
                            created.setColor(vi.color().trim());
                            created.setPrice(vi.price().doubleValue());
                            em.persist(created);
                            keptVariantIds.add(created.getVariantId());
                            activeBySku.put(sku.toLowerCase(Locale.ROOT), created);
                        }
                    }

                    // Giữ lại các biến thể cũ đã có lịch sử đơn/giỏ/kho
                    for (ProductVariant ev : existingVariants) {
                        if (keptVariantIds.contains(ev.getVariantId())) {
                            continue;
                        }
                        if (hasVariantHistory(em, ev.getVariantId())) {
                            String evPair = ev.getColor().trim().toLowerCase(Locale.ROOT) + "|"
                                    + ev.getSize().trim().toLowerCase(Locale.ROOT);
                            if (requestedPairs.contains(evPair)) {
                                throw ProductServiceException.conflict("DUPLICATE_VARIANT_PAIR",
                                        "Cặp màu–size trùng với biến thể cũ đã có lịch sử: "
                                                + ev.getColor() + " / " + ev.getSize());
                            }
                            activeBySku.putIfAbsent(ev.getSku().toLowerCase(Locale.ROOT), ev);
                            keptVariantIds.add(ev.getVariantId());
                        }
                    }
                } else {
                    for (ProductVariant ev : existingVariants) {
                        activeBySku.put(ev.getSku().toLowerCase(Locale.ROOT), ev);
                        keptVariantIds.add(ev.getVariantId());
                    }
                }

                // Thay thế ảnh trong cùng giao dịch trước khi dọn biến thể cũ không còn lịch sử/ảnh
                if (input.images() != null) {
                    List<ProductImage> existingImages = em.createQuery(
                                    "SELECT i FROM ProductImage i WHERE i.productId = :id",
                                    ProductImage.class)
                            .setParameter("id", id)
                            .getResultList();
                    for (ProductImage ei : existingImages) {
                        em.remove(ei);
                    }
                    em.flush();

                    for (ProductImageRequest ii : input.images()) {
                        ProductImage img = new ProductImage();
                        img.setImageId(generateId("IMG-"));
                        img.setProductId(id);
                        img.setImageUrl(ii.imageUrl().trim());
                        img.setThumbnail(ii.thumbnail());
                        img.setVariant(resolveImageVariantBySku(ii, activeBySku));
                        em.persist(img);
                    }
                }

                em.flush();

                // Chỉ xóa biến thể bị bỏ nếu không còn lịch sử và không còn ảnh tham chiếu
                if (input.variants() != null) {
                    for (ProductVariant ev : existingVariants) {
                        if (!keptVariantIds.contains(ev.getVariantId())
                                && !hasVariantHistory(em, ev.getVariantId())
                                && !exists(em, "SELECT i.imageId FROM ProductImage i WHERE i.variant.variantId = :id",
                                ev.getVariantId())) {
                            em.remove(ev);
                        }
                    }
                }

                em.flush();
                ProductDetailResponse detail = productService.buildProductDetail(em, id, false);
                tx.commit();
                return detail;
            } catch (RuntimeException e) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw e;
            }
        }
    }

    public ProductDetailResponse setActive(String productId, boolean active) {
        String id = normalizeRequired(productId, "INVALID_PRODUCT_ID", "Mã sản phẩm không hợp lệ");
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            EntityTransaction tx = em.getTransaction();
            tx.begin();
            try {
                Product product = em.find(Product.class, id);
                if (product == null) {
                    throw ProductServiceException.notFound("PRODUCT_NOT_FOUND", "Không tìm thấy sản phẩm: " + id);
                }
                product.setActive(active);
                em.flush();
                ProductDetailResponse detail = productService.buildProductDetail(em, id, false);
                tx.commit();
                return detail;
            } catch (RuntimeException e) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw e;
            }
        }
    }

    private static void validateBasicInput(ProductRequest input) {
        if (input == null) {
            throw ProductServiceException.badRequest("INVALID_INPUT", "Dữ liệu sản phẩm không được rỗng");
        }
        normalizeRequired(input.productName(), "PRODUCT_NAME_REQUIRED", "Tên sản phẩm không được rỗng");
        if (input.basePrice() == null || input.basePrice().compareTo(BigDecimal.ZERO) < 0) {
            throw ProductServiceException.badRequest("INVALID_BASE_PRICE", "Giá cơ bản phải lớn hơn hoặc bằng 0");
        }
        normalizeRequired(input.categoryId(), "CATEGORY_REQUIRED", "Danh mục không được rỗng");
        normalizeRequired(input.brandId(), "BRAND_REQUIRED", "Thương hiệu không được rỗng");
    }

    private static void validateVariantsInput(List<VariantRequest> variants) {
        Set<String> seenSkus = new HashSet<>();
        Set<String> seenColorSize = new HashSet<>();
        for (VariantRequest v : variants) {
            if (v == null) {
                throw ProductServiceException.badRequest("INVALID_VARIANT", "Dữ liệu biến thể không hợp lệ");
            }
            String sku = normalizeRequired(v.sku(), "SKU_REQUIRED", "SKU không được rỗng");
            String size = normalizeRequired(v.size(), "SIZE_REQUIRED", "Size không được rỗng");
            String color = normalizeRequired(v.color(), "COLOR_REQUIRED", "Màu sắc không được rỗng");
            if (v.price() == null || v.price().compareTo(BigDecimal.ZERO) < 0) {
                throw ProductServiceException.badRequest("INVALID_VARIANT_PRICE", "Giá biến thể phải lớn hơn hoặc bằng 0");
            }
            if (!seenSkus.add(sku.toLowerCase(Locale.ROOT))) {
                throw ProductServiceException.conflict("DUPLICATE_SKU", "SKU bị trùng trong danh sách: " + sku);
            }
            String pairKey = color.toLowerCase(Locale.ROOT) + "|" + size.toLowerCase(Locale.ROOT);
            if (!seenColorSize.add(pairKey)) {
                throw ProductServiceException.conflict("DUPLICATE_VARIANT_PAIR",
                        "Cặp màu–size bị trùng: " + color + " / " + size);
            }
        }
    }

    private static void validateImagesInput(List<ProductImageRequest> images) {
        if (images == null || images.isEmpty()) {
            return;
        }
        int thumbnailCount = 0;
        for (ProductImageRequest img : images) {
            if (img == null) {
                throw ProductServiceException.badRequest("INVALID_IMAGE", "Dữ liệu ảnh không hợp lệ");
            }
            String url = normalizeRequired(img.imageUrl(), "IMAGE_URL_REQUIRED", "Đường dẫn ảnh không được rỗng");
            if (url.toLowerCase(Locale.ROOT).startsWith("blob:")) {
                throw ProductServiceException.badRequest("INVALID_IMAGE_URL",
                        "Không chấp nhận đường dẫn blob tạm của trình duyệt");
            }
            if (img.thumbnail()) {
                thumbnailCount++;
            }
        }
        if (thumbnailCount == 0) {
            throw ProductServiceException.badRequest("THUMBNAIL_REQUIRED", "Cần chọn đúng 1 ảnh đại diện");
        }
        if (thumbnailCount > 1) {
            throw ProductServiceException.badRequest("MULTIPLE_THUMBNAILS", "Chỉ được chọn 1 ảnh đại diện");
        }
    }

    private static Category requireCategory(EntityManager em, String categoryId) {
        String id = normalizeRequired(categoryId, "CATEGORY_REQUIRED", "Danh mục không được rỗng");
        Category category = em.find(Category.class, id);
        if (category == null) {
            throw ProductServiceException.notFound("CATEGORY_NOT_FOUND", "Không tìm thấy danh mục: " + id);
        }
        return category;
    }

    private static Brand requireBrand(EntityManager em, String brandId) {
        String id = normalizeRequired(brandId, "BRAND_REQUIRED", "Thương hiệu không được rỗng");
        Brand brand = em.find(Brand.class, id);
        if (brand == null) {
            throw ProductServiceException.notFound("BRAND_NOT_FOUND", "Không tìm thấy thương hiệu: " + id);
        }
        return brand;
    }

    private static void ensureSkuAvailable(EntityManager em, String sku, String excludeVariantId) {
        List<String> matches = em.createQuery(
                        "SELECT v.variantId FROM ProductVariant v WHERE LOWER(v.sku) = :sku",
                        String.class)
                .setParameter("sku", sku.toLowerCase(Locale.ROOT))
                .getResultList();
        for (String existingId : matches) {
            if (excludeVariantId == null || !existingId.equals(excludeVariantId)) {
                throw ProductServiceException.conflict("SKU_EXISTS", "SKU đã tồn tại: " + sku);
            }
        }
    }

    private static ProductVariant resolveImageVariantBySku(ProductImageRequest imageRequest,
                                                           Map<String, ProductVariant> bySku) {
        String sku = trimToNull(imageRequest.sku());
        if (sku == null) {
            return null;
        }
        ProductVariant v = bySku.get(sku.toLowerCase(Locale.ROOT));
        if (v == null) {
            throw ProductServiceException.badRequest("INVALID_IMAGE_SKU",
                    "Ảnh tham chiếu SKU không thuộc sản phẩm: " + sku);
        }
        return v;
    }

    private static boolean hasVariantHistory(EntityManager em, String variantId) {
        return exists(em, "SELECT c.quantity FROM CartItem c WHERE c.id.variantId = :id", variantId)
                || exists(em, "SELECT o.orderItemId FROM OrderItem o WHERE o.variantId = :id", variantId)
                || exists(em, "SELECT i.logId FROM InventoryLog i WHERE i.variantId = :id", variantId);
    }

    private static boolean exists(EntityManager em, String jpql, String id) {
        return !em.createQuery(jpql)
                .setParameter("id", id)
                .setMaxResults(1)
                .getResultList()
                .isEmpty();
    }

    private static String generateId(String prefix) {
        return prefix + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase(Locale.ROOT);
    }
}
