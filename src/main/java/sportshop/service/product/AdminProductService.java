package sportshop.service.product;

import sportshop.dao.product.ProductDAO;
import sportshop.dto.common.PageResponse;
import sportshop.dto.product.ProductDetailResponse;
import sportshop.dto.product.ProductImageRequest;
import sportshop.dto.product.ProductQuery;
import sportshop.dto.product.ProductRequest;
import sportshop.dto.product.VariantRequest;
import sportshop.model.product.Product;
import sportshop.model.product.ProductImage;
import sportshop.model.product.ProductVariant;

import java.math.BigDecimal;
import java.util.ArrayList;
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
        return productService.loadProductDetail(id, false);
    }

    public ProductDetailResponse create(ProductRequest input) {
        validateBasicInput(input);
        if (input.variants() == null || input.variants().isEmpty()) {
            throw new IllegalArgumentException("Sản phẩm cần ít nhất 1 biến thể");
        }
        validateVariantsInput(input.variants());
        validateImagesInput(input.images());

        String productId = generateId("P-");
        Product product = new Product();
        product.setProductId(productId);
        product.setProductName(input.productName().trim());
        product.setGender(input.gender() != null ? input.gender().trim() : "");
        product.setBasePrice(input.basePrice().doubleValue());
        product.setActive(true);

        // Khi tạo mới, variantId luôn do server sinh và ảnh ghép với biến thể theo SKU
        List<ProductVariant> variants = buildVariants(input.variants(), false);
        Map<String, String> imageSkuByImageId = new HashMap<>();
        List<ProductImage> images = buildImages(input.images(), productId, imageSkuByImageId);

        ProductDAO.createWithDetails(
                product,
                input.categoryId().trim(),
                input.brandId().trim(),
                variants,
                images,
                imageSkuByImageId
        );

        return productService.loadProductDetail(productId, false);
    }

    public ProductDetailResponse update(String productId, ProductRequest input) {
        String id = normalizeRequired(productId, "Mã sản phẩm không hợp lệ");
        validateBasicInput(input);
        if (input.variants() != null) {
            if (input.variants().isEmpty()) {
                throw new IllegalArgumentException("Sản phẩm cần ít nhất 1 biến thể");
            }
            validateVariantsInput(input.variants());
        }
        if (input.images() != null) {
            validateImagesInput(input.images());
        }

        List<ProductVariant> variants = input.variants() != null ? buildVariants(input.variants(), true) : null;
        Map<String, String> imageSkuByImageId = new HashMap<>();
        List<ProductImage> images = input.images() != null ? buildImages(input.images(), id, imageSkuByImageId) : null;

        ProductDAO.updateWithDetails(
                id,
                input.productName().trim(),
                input.gender() != null ? input.gender().trim() : null,
                input.basePrice().doubleValue(),
                input.categoryId().trim(),
                input.brandId().trim(),
                variants,
                images,
                imageSkuByImageId
        );

        return productService.loadProductDetail(id, false);
    }

    public ProductDetailResponse setActive(String productId, boolean active) {
        String id = normalizeRequired(productId, "Mã sản phẩm không hợp lệ");
        boolean updated = ProductDAO.updateActiveStatus(id, active);
        if (!updated) {
            throw new NoSuchElementException("Không tìm thấy sản phẩm: " + id);
        }
        return productService.loadProductDetail(id, false);
    }

    private static List<ProductVariant> buildVariants(List<VariantRequest> requests, boolean allowExistingId) {
        List<ProductVariant> result = new ArrayList<>(requests.size());
        for (VariantRequest vr : requests) {
            String variantId = allowExistingId ? trimToNull(vr.variantId()) : null;
            ProductVariant v = new ProductVariant();
            v.setVariantId(variantId != null ? variantId : generateId("V-"));
            v.setSku(vr.sku().trim());
            v.setSize(vr.size().trim());
            v.setColor(vr.color().trim());
            v.setPrice(vr.price().doubleValue());
            result.add(v);
        }
        return result;
    }

    private static List<ProductImage> buildImages(List<ProductImageRequest> requests,
                                                  String productId,
                                                  Map<String, String> imageSkuByImageId) {
        if (requests == null) {
            return null;
        }
        List<ProductImage> result = new ArrayList<>(requests.size());
        for (ProductImageRequest ir : requests) {
            String imageId = generateId("IMG-");
            ProductImage img = new ProductImage();
            img.setImageId(imageId);
            img.setProductId(productId);
            img.setImageUrl(ir.imageUrl().trim());
            img.setThumbnail(ir.thumbnail());
            result.add(img);
            String sku = trimToNull(ir.sku());
            if (sku != null) {
                imageSkuByImageId.put(imageId, sku);
            }
        }
        return result;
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

    private static String generateId(String prefix) {
        return prefix + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase(Locale.ROOT);
    }
}
