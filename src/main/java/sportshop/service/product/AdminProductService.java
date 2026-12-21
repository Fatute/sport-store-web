package sportshop.service.product;

import sportshop.dao.product.*;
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
import java.util.ArrayList;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.UUID;

import static sportshop.service.product.ProductService.normalizeRequired;
import static sportshop.service.product.ProductService.trimToNull;

public class AdminProductService {
    private final ProductService productService = new ProductService();

    public PageResponse<ProductDetailResponse> list(ProductQuery query) {
        return productService.listProductDetails(query, false);
    }

    public ProductDetailResponse get(String productId) {
        String id = normalizeRequired(productId, "Mã sản phẩm không hợp lệ");
        return productService.buildProductDetail(id, false);
    }

    public ProductDetailResponse create(ProductRequest input) {
        validateBasicInput(input);
        Product product = new Product();
        product.setProductId(generateId("P-"));
        product.setGender("");
        product.setActive(true);
        return save(product, input, true);
    }

    public ProductDetailResponse update(String productId, ProductRequest input) {
        String id = normalizeRequired(productId, "Mã sản phẩm không hợp lệ");
        validateBasicInput(input);
        Product product = ProductDAO.findById(id);
        if (product == null) {
            throw new NoSuchElementException("Không tìm thấy sản phẩm: " + id);
        }
        return save(product, input, false);
    }

    private ProductDetailResponse save(Product product, ProductRequest input, boolean creating) {
        String id = product.getProductId();
        product.setProductName(input.productName().trim());
        if (input.gender() != null) {
            product.setGender(input.gender().trim());
        }
        product.setBasePrice(input.basePrice().doubleValue());
        product.setCategory(requireCategory(input.categoryId()));
        product.setBrand(requireBrand(input.brandId()));

        List<ProductVariant> oldVariants = creating ? List.of() : ProductVariantDAO.findByProductId(id);
        List<String> removed = new ArrayList<>();
        List<ProductVariant> variants = oldVariants;
        if (creating || input.variants() != null) {
            variants = prepareVariants(product, input.variants(), oldVariants, removed, creating);
        }
        List<ProductImage> images = prepareImages(id, input.images(), variants);
        ProductDAO.saveDetails(product, creating, input.variants() == null ? List.of() : variants, images, removed);
        return get(id);
    }

    private List<ProductVariant> prepareVariants(Product product, List<VariantRequest> requests,
                                                  List<ProductVariant> oldVariants, List<String> removed,
                                                  boolean creating) {
        if (requests == null || requests.isEmpty()) {
            throw new IllegalArgumentException("Sản phẩm cần ít nhất 1 biến thể");
        }
        validateVariantsInput(requests);
        Map<String, ProductVariant> remaining = new LinkedHashMap<>();
        for (ProductVariant variant : oldVariants) {
            remaining.put(variant.getVariantId(), variant);
        }

        List<ProductVariant> variants = new ArrayList<>();
        Set<String> pairs = new HashSet<>();
        for (VariantRequest request : requests) {
            String id = creating ? null : trimToNull(request.variantId());
            String sku = request.sku().trim();
            ensureSkuAvailable(sku, id);
            ProductVariant variant;
            if (id == null) {
                variant = new ProductVariant();
                variant.setVariantId(generateId("V-"));
                variant.setProduct(product);
            } else {
                variant = remaining.remove(id);
                if (variant == null) {
                    throw new IllegalArgumentException("Biến thể không thuộc sản phẩm hoặc bị lặp: " + id);
                }
            }
            variant.setSku(sku);
            variant.setSize(request.size().trim());
            variant.setColor(request.color().trim());
            variant.setPrice(request.price().doubleValue());
            pairs.add(colorSize(variant));
            variants.add(variant);
        }

        // Giữ lại biến thể đã được dùng trong giỏ, đơn hàng hoặc kho.
        for (ProductVariant old : remaining.values()) {
            if (!ProductVariantDAO.hasHistory(old.getVariantId())) {
                removed.add(old.getVariantId());
            } else if (pairs.contains(colorSize(old))) {
                throw new IllegalStateException("Cặp màu–size trùng với biến thể cũ đã có lịch sử");
            } else {
                variants.add(old);
            }
        }
        return variants;
    }

    private String colorSize(ProductVariant variant) {
        return (variant.getColor().trim() + "|" + variant.getSize().trim()).toLowerCase(Locale.ROOT);
    }

    private List<ProductImage> prepareImages(String id, List<ProductImageRequest> requests,
                                             List<ProductVariant> variants) {
        if (requests == null) return null; // Giữ nguyên ảnh khi không gửi danh sách mới.
        validateImagesInput(requests);
        Map<String, ProductVariant> bySku = new HashMap<>();
        for (ProductVariant variant : variants) {
            bySku.put(variant.getSku().toLowerCase(Locale.ROOT), variant);
        }
        List<ProductImage> images = new ArrayList<>();
        for (ProductImageRequest request : requests) {
            ProductImage image = new ProductImage();
            image.setImageId(generateId("IMG-"));
            image.setProductId(id);
            image.setImageUrl(request.imageUrl().trim());
            image.setThumbnail(request.thumbnail());
            image.setVariant(resolveImageVariantBySku(request, bySku));
            images.add(image);
        }
        return images;
    }

    public ProductDetailResponse setActive(String productId, boolean active) {
        String id = normalizeRequired(productId, "Mã sản phẩm không hợp lệ");
        if (!ProductDAO.updateActiveStatus(id, active)) {
            throw new NoSuchElementException("Không tìm thấy sản phẩm: " + id);
        }
        return get(id);
    }

    private static void validateBasicInput(ProductRequest input) {
        if (input == null) {
            throw new IllegalArgumentException("Dữ liệu sản phẩm không được rỗng");
        }
        normalizeRequired(input.productName(), "Tên sản phẩm không được rỗng");
        if (input.basePrice() == null || input.basePrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Giá cơ bản phải lớn hơn hoặc bằng 0");
        }
        normalizeRequired(input.categoryId(), "Danh mục không được rỗng");
        normalizeRequired(input.brandId(), "Thương hiệu không được rỗng");
    }

    private static void validateVariantsInput(List<VariantRequest> variants) {
        Set<String> seenSkus = new HashSet<>();
        Set<String> seenColorSize = new HashSet<>();
        for (VariantRequest v : variants) {
            if (v == null) {
                throw new IllegalArgumentException("Dữ liệu biến thể không hợp lệ");
            }
            String sku = normalizeRequired(v.sku(), "SKU không được rỗng");
            String size = normalizeRequired(v.size(), "Size không được rỗng");
            String color = normalizeRequired(v.color(), "Màu sắc không được rỗng");
            if (v.price() == null || v.price().compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Giá biến thể phải lớn hơn hoặc bằng 0");
            }
            if (!seenSkus.add(sku.toLowerCase(Locale.ROOT))) {
                throw new IllegalStateException("SKU bị trùng trong danh sách: " + sku);
            }
            String pairKey = color.toLowerCase(Locale.ROOT) + "|" + size.toLowerCase(Locale.ROOT);
            if (!seenColorSize.add(pairKey)) {
                throw new IllegalStateException("Cặp màu–size bị trùng: " + color + " / " + size);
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
                throw new IllegalArgumentException("Dữ liệu ảnh không hợp lệ");
            }
            String url = normalizeRequired(img.imageUrl(), "Đường dẫn ảnh không được rỗng");
            if (url.toLowerCase(Locale.ROOT).startsWith("blob:")) {
                throw new IllegalArgumentException("Không chấp nhận đường dẫn blob tạm của trình duyệt");
            }
            if (img.thumbnail()) {
                thumbnailCount++;
            }
        }
        if (thumbnailCount == 0) {
            throw new IllegalArgumentException("Cần chọn đúng 1 ảnh đại diện");
        }
        if (thumbnailCount > 1) {
            throw new IllegalArgumentException("Chỉ được chọn 1 ảnh đại diện");
        }
    }

    private static Category requireCategory(String categoryId) {
        String id = normalizeRequired(categoryId, "Danh mục không được rỗng");
        Category category = CategoryDAO.findById(id);
        if (category == null) {
            throw new NoSuchElementException("Không tìm thấy danh mục: " + id);
        }
        return category;
    }

    private static Brand requireBrand(String brandId) {
        String id = normalizeRequired(brandId, "Thương hiệu không được rỗng");
        Brand brand = BrandDAO.findById(id);
        if (brand == null) {
            throw new NoSuchElementException("Không tìm thấy thương hiệu: " + id);
        }
        return brand;
    }

    private static void ensureSkuAvailable(String sku, String excludeVariantId) {
        List<String> matches = ProductVariantDAO.findIdsBySku(sku);
        for (String existingId : matches) {
            if (excludeVariantId == null || !existingId.equals(excludeVariantId)) {
                throw new IllegalStateException("SKU đã tồn tại: " + sku);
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
            throw new IllegalArgumentException("Ảnh tham chiếu SKU không thuộc sản phẩm: " + sku);
        }
        return v;
    }

    private static String generateId(String prefix) {
        return prefix + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase(Locale.ROOT);
    }
}
