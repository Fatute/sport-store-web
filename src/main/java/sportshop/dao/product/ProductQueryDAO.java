package sportshop.dao.product;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import sportshop.dto.product.ProductQuery;
import sportshop.model.product.Product;
import sportshop.model.product.ProductImage;
import sportshop.model.product.ProductVariant;
import sportshop.util.DBUtil;

import java.math.BigDecimal;
import java.util.*;

public class ProductQueryDAO {
    private record FilterSpec(String where, String orderBy, Map<String, Object> params) {}

    private static FilterSpec buildFilter(ProductQuery query, boolean activeOnly) {
        BigDecimal minPrice = query != null ? query.minPrice() : null;
        BigDecimal maxPrice = query != null ? query.maxPrice() : null;

        StringBuilder where = new StringBuilder(" WHERE 1 = 1");
        Map<String, Object> params = new LinkedHashMap<>();

        if (activeOnly) {
            where.append(" AND p.active = :active");
            params.put("active", true);
        }

        if (query != null) {
            String keyword = trimToNull(query.keyword());
            if (keyword != null) {
                where.append(" AND LOWER(p.productName) LIKE :keyword");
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

    public static long countProducts(ProductQuery query, boolean activeOnly) {
        FilterSpec filter = buildFilter(query, activeOnly);
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            TypedQuery<Long> countQuery = em.createQuery(
                    "SELECT COUNT(p) FROM Product p" + filter.where(), Long.class);
            filter.params().forEach(countQuery::setParameter);
            return countQuery.getSingleResult();
        }
    }

    public static List<Product> fetchProducts(ProductQuery query, boolean activeOnly, int page, int size) {
        FilterSpec filter = buildFilter(query, activeOnly);
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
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

    public static Map<String, List<ProductImage>> loadImagesByProducts(List<String> productIds) {
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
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
    }

    public static Map<String, List<ProductVariant>> loadVariantsByProducts(List<String> productIds) {
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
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
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
