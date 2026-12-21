package sportshop.service.product;

import sportshop.dao.product.*;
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
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

public class ProductService {
    public static final int DEFAULT_PAGE = 1;
    public static final int DEFAULT_SIZE = 12;

    private final InventoryService inventoryService = new InventoryService();

    public PageResponse<ProductCardResponse> listProducts(ProductQuery query) {
        int page = normalizePage(query);
        int size = normalizeSize(query);
        validatePrices(query);

        long total = ProductQueryDAO.countProducts(query, true);
        if (total == 0) {
            return new PageResponse<>(List.of(), page, size, 0);
        }

        List<Product> products = ProductQueryDAO.fetchProducts(query, true, page, size);
        if (products.isEmpty()) {
            return new PageResponse<>(List.of(), page, size, total);
        }

        List<String> productIds = extractProductIds(products);
        Map<String, List<ProductImage>> imagesByProduct = ProductQueryDAO.loadImagesByProducts(productIds);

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

    PageResponse<ProductDetailResponse> listProductDetails(ProductQuery query, boolean activeOnly) {
        int page = normalizePage(query);
        int size = normalizeSize(query);
        validatePrices(query);

        long total = ProductQueryDAO.countProducts(query, activeOnly);
        if (total == 0) {
            return new PageResponse<>(List.of(), page, size, 0);
        }

        List<Product> products = ProductQueryDAO.fetchProducts(query, activeOnly, page, size);
        if (products.isEmpty()) {
            return new PageResponse<>(List.of(), page, size, total);
        }

        List<String> productIds = extractProductIds(products);
        Map<String, List<ProductVariant>> variantsByProduct = ProductQueryDAO.loadVariantsByProducts(productIds);
        Map<String, List<ProductImage>> imagesByProduct = ProductQueryDAO.loadImagesByProducts(productIds);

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

    public ProductDetailResponse getProductDetail(String productId) {
        String id = normalizeRequired(productId, "Mã sản phẩm không hợp lệ");
        return buildProductDetail(id, true);
    }

    public VariantResponse getVariant(String variantId) {
        String id = normalizeRequired(variantId, "Mã biến thể không hợp lệ");
        ProductVariant v = ProductVariantDAO.findById(id);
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

    ProductDetailResponse buildProductDetail(String productId, boolean activeOnly) {
        Product p = ProductDAO.findProductDetail(productId);
        if (p == null) {
            throw new NoSuchElementException("Không tìm thấy sản phẩm: " + productId);
        }
        if (activeOnly && !p.isActive()) {
            throw new NoSuchElementException("Sản phẩm đã ngừng bán: " + productId);
        }

        List<ProductVariant> variants = ProductVariantDAO.findByProductId(productId);
        List<ProductImage> images = ProductImageDAO.findByProductId(productId);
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

    private void validatePrices(ProductQuery query) {
        BigDecimal minPrice = query != null ? query.minPrice() : null;
        BigDecimal maxPrice = query != null ? query.maxPrice() : null;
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
