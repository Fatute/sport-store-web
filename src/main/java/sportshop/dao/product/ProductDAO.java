package sportshop.dao.product;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.LockModeType;
import sportshop.model.product.Brand;
import sportshop.model.product.Category;
import sportshop.model.product.Product;
import sportshop.model.product.ProductImage;
import sportshop.model.product.ProductVariant;
import sportshop.util.DBUtil;

import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ProductDAO {
    public static void insert(Product product) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            em.persist(product);
            trans.commit();
        } catch (RuntimeException e) {
            if (trans.isActive()) trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public static void update(Product product) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            em.merge(product);
            trans.commit();
        } catch (RuntimeException e) {
            if (trans.isActive()) trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public static boolean delete(Product product) {
        if (product == null) {
            return false;
        }
        return delete(product.getProductId());
    }

    public static boolean delete(String productId) {
        if (productId == null || productId.trim().isEmpty()) {
            return false;
        }
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            Product p = em.find(Product.class, productId);
            if (p == null) {
                trans.rollback();
                return false;
            }
            Long variantCount = em.createQuery(
                            "SELECT COUNT(v) FROM ProductVariant v WHERE v.product.productId = :id", Long.class)
                    .setParameter("id", productId)
                    .getSingleResult();
            Long imageCount = em.createQuery(
                            "SELECT COUNT(i) FROM ProductImage i WHERE i.productId = :id", Long.class)
                    .setParameter("id", productId)
                    .getSingleResult();
            if (variantCount > 0 || imageCount > 0
                    || !em.createQuery("SELECT r.reviewId FROM Review r WHERE r.product.productId = :id")
                        .setParameter("id", productId).setMaxResults(1).getResultList().isEmpty()) {
                trans.rollback();
                return false;
            }
            em.remove(p);
            trans.commit();
            return true;
        } catch (RuntimeException e) {
            if (trans.isActive()) trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public static Product findById(String id) {
        if (id == null || id.trim().isEmpty()) {
            return null;
        }
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            return em.find(Product.class, id);
        } finally {
            em.close();
        }
    }

    public static List<Product> findAll() {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            return em.createQuery("SELECT p FROM Product p", Product.class).getResultList();
        } finally {
            em.close();
        }
    }

    public static List<Product> findActiveProducts() {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            return em.createQuery("SELECT p FROM Product p WHERE p.active = true", Product.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public static List<Product> findByCategoryId(String id) {
        if (id == null || id.trim().isEmpty()) {
            return List.of();
        }
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            return em.createQuery(
                            "SELECT p FROM Product p WHERE p.category.categoryId = :categoryId", Product.class)
                    .setParameter("categoryId", id)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public static List<Product> findByBrandId(String id) {
        if (id == null || id.trim().isEmpty()) {
            return List.of();
        }
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            return em.createQuery(
                            "SELECT p FROM Product p WHERE p.brand.brandId = :brandId", Product.class)
                    .setParameter("brandId", id)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public static List<Product> searchByName(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return List.of();
        }
        String pattern = "%" + keyword.trim().toLowerCase() + "%";
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            return em.createQuery(
                            "SELECT p FROM Product p WHERE LOWER(p.productName) LIKE :keyword", Product.class)
                    .setParameter("keyword", pattern)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public static List<Product> findByPriceRange(Double minPrice, Double maxPrice) {
        if (minPrice == null && maxPrice == null) {
            return List.of();
        }
        if (minPrice != null && maxPrice != null && minPrice > maxPrice) {
            Double tmp = minPrice;
            minPrice = maxPrice;
            maxPrice = tmp;
        }

        StringBuilder jpql = new StringBuilder("SELECT p FROM Product p WHERE 1 = 1");
        if (minPrice != null) {
            jpql.append(" AND p.basePrice >= :min");
        }
        if (maxPrice != null) {
            jpql.append(" AND p.basePrice <= :max");
        }
        jpql.append(" ORDER BY p.basePrice");

        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            TypedQuery<Product> q = em.createQuery(jpql.toString(), Product.class);
            if (minPrice != null) {
                q.setParameter("min", minPrice);
            }
            if (maxPrice != null) {
                q.setParameter("max", maxPrice);
            }
            return q.getResultList();
        } finally {
            em.close();
        }
    }

    public static boolean updateActiveStatus(String id, boolean active) {
        if (id == null || id.trim().isEmpty()) {
            return false;
        }
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            Product p = em.find(Product.class, id);
            if (p == null) {
                trans.rollback();
                return false;
            }
            p.setActive(active);
            trans.commit();
            return true;
        } catch (RuntimeException e) {
            if (trans.isActive()) trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public static List<Product> findWithPagination(int page, int pageSize) {
        if (page < 1) {
            page = 1;
        }
        if (pageSize <= 0) {
            return List.of();
        }
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            return em.createQuery("SELECT p FROM Product p ORDER BY p.productId", Product.class)
                    .setFirstResult((page - 1) * pageSize)
                    .setMaxResults(pageSize)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public static Product findProductDetail(String productId) {
        if (productId == null || productId.trim().isEmpty()) {
            return null;
        }
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            List<Product> list = em.createQuery(
                            "SELECT DISTINCT p FROM Product p " +
                                    "LEFT JOIN FETCH p.category " +
                                    "LEFT JOIN FETCH p.brand " +
                                    "LEFT JOIN FETCH p.variants " +
                                    "WHERE p.productId = :id", Product.class)
                    .setParameter("id", productId)
                    .getResultList();
            return list.isEmpty() ? null : list.get(0);
        } finally {
            em.close();
        }
    }

    public static long countByFilter(boolean activeOnly, String keyword, String categoryId,
                                     String brandId, Double minPrice, Double maxPrice) {
        return countByFilter(activeOnly, keyword, categoryId, brandId, minPrice, maxPrice, null);
    }

    public static long countByFilter(boolean activeOnly, String keyword, String categoryId,
                                     String brandId, Double minPrice, Double maxPrice,
                                     Collection<String> allowedProductIds) {
        if (allowedProductIds != null && allowedProductIds.isEmpty()) {
            return 0L;
        }
        Map<String, Object> params = new LinkedHashMap<>();
        String where = buildFilterWhere(activeOnly, keyword, categoryId, brandId, minPrice, maxPrice,
                allowedProductIds, params);
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            TypedQuery<Long> q = em.createQuery("SELECT COUNT(p) FROM Product p" + where, Long.class);
            params.forEach(q::setParameter);
            return q.getSingleResult();
        } finally {
            em.close();
        }
    }

    public static List<Product> findByFilter(boolean activeOnly, String keyword, String categoryId,
                                             String brandId, Double minPrice, Double maxPrice,
                                             String sort, int page, int size) {
        return findByFilter(activeOnly, keyword, categoryId, brandId, minPrice, maxPrice, null, sort, page, size);
    }

    public static List<Product> findByFilter(boolean activeOnly, String keyword, String categoryId,
                                             String brandId, Double minPrice, Double maxPrice,
                                             Collection<String> allowedProductIds,
                                             String sort, int page, int size) {
        if (page < 1) {
            page = 1;
        }
        if (size <= 0) {
            return List.of();
        }
        if (allowedProductIds != null && allowedProductIds.isEmpty()) {
            return List.of();
        }
        Map<String, Object> params = new LinkedHashMap<>();
        String where = buildFilterWhere(activeOnly, keyword, categoryId, brandId, minPrice, maxPrice,
                allowedProductIds, params);
        String orderBy = resolveOrderBy(sort);

        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            TypedQuery<Product> q = em.createQuery(
                    "SELECT p FROM Product p " +
                            "LEFT JOIN FETCH p.category " +
                            "LEFT JOIN FETCH p.brand" +
                            where + " " + orderBy,
                    Product.class);
            params.forEach(q::setParameter);
            q.setFirstResult((page - 1) * size);
            q.setMaxResults(size);
            return q.getResultList();
        } finally {
            em.close();
        }
    }

    // Lấy các mã sản phẩm đang có ít nhất một biến thể còn tồn kho > 0 (dùng để lọc trước khi phân trang).
    public static List<String> findAvailableProductIds() {
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            List<String> inStockVariantIds = em.createQuery(
                    "SELECT l.variantId FROM InventoryLog l " +
                            "GROUP BY l.variantId " +
                            "HAVING SUM(l.quantityChange) > 0",
                    String.class).getResultList();
            if (inStockVariantIds.isEmpty()) {
                return List.of();
            }
            return em.createQuery(
                    "SELECT DISTINCT v.product.productId FROM ProductVariant v " +
                            "WHERE v.variantId IN :variantIds",
                    String.class)
                    .setParameter("variantIds", inStockVariantIds)
                    .getResultList();
        }
    }

    // Lấy danh sách sản phẩm đang bán kèm danh mục và thương hiệu theo danh sách mã sản phẩm.
    public static List<Product> findActiveByIds(Collection<String> productIds) {
        if (productIds == null || productIds.isEmpty()) {
            return List.of();
        }
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            return em.createQuery(
                    "SELECT p FROM Product p " +
                            "LEFT JOIN FETCH p.category " +
                            "LEFT JOIN FETCH p.brand " +
                            "WHERE p.active = true AND p.productId IN :ids",
                    Product.class)
                    .setParameter("ids", productIds)
                    .getResultList();
        }
    }

    // Lấy toàn bộ sản phẩm đang bán kèm danh mục và thương hiệu (dùng cho gợi ý trang chủ).
    public static List<Product> findActiveWithCategoryAndBrand() {
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            return em.createQuery(
                    "SELECT p FROM Product p " +
                            "LEFT JOIN FETCH p.category " +
                            "LEFT JOIN FETCH p.brand " +
                            "WHERE p.active = true ORDER BY p.productId ASC",
                    Product.class).getResultList();
        }
    }

    // Xây dựng mệnh đề WHERE chung cho bộ lọc sản phẩm.
    private static String buildFilterWhere(boolean activeOnly, String keyword, String categoryId,
                                           String brandId, Double minPrice, Double maxPrice,
                                           Collection<String> allowedProductIds,
                                           Map<String, Object> params) {
        StringBuilder where = new StringBuilder(" WHERE 1 = 1");
        if (activeOnly) {
            where.append(" AND p.active = true");
        }
        if (allowedProductIds != null) {
            where.append(" AND p.productId IN :allowedIds");
            params.put("allowedIds", allowedProductIds);
        }
        if (keyword != null && !keyword.isBlank()) {
            where.append(" AND (LOWER(p.productName) LIKE :keyword OR LOWER(p.productId) LIKE :keyword)");
            params.put("keyword", "%" + keyword.trim().toLowerCase(Locale.ROOT) + "%");
        }
        if (categoryId != null && !categoryId.isBlank()) {
            where.append(" AND p.category.categoryId = :categoryId");
            params.put("categoryId", categoryId.trim());
        }
        if (brandId != null && !brandId.isBlank()) {
            where.append(" AND p.brand.brandId = :brandId");
            params.put("brandId", brandId.trim());
        }
        if (minPrice != null) {
            where.append(" AND p.basePrice >= :minPrice");
            params.put("minPrice", minPrice);
        }
        if (maxPrice != null) {
            where.append(" AND p.basePrice <= :maxPrice");
            params.put("maxPrice", maxPrice);
        }
        return where.toString();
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

    // Lưu sản phẩm, biến thể và ảnh trong cùng một giao dịch.
    public static void saveDetails(Product product, boolean creating, List<ProductVariant> variants,
                                   List<ProductImage> images, List<String> removedIds) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            String id = product.getProductId();
            if (creating) {
                em.persist(product);
            } else {
                Product current = em.find(Product.class, id, LockModeType.PESSIMISTIC_WRITE);
                if (current == null) throw new IllegalStateException("Sản phẩm đã bị xóa");
                current.setProductName(product.getProductName());
                current.setGender(product.getGender());
                current.setBasePrice(product.getBasePrice());
                current.setCategory(product.getCategory());
                current.setBrand(product.getBrand());
            }

            for (ProductVariant variant : variants) {
                if (creating) em.persist(variant);
                else em.merge(variant);
            }
            if (images != null) {
                replaceImages(em, id, images);
            }
            for (String variantId : removedIds) {
                ProductVariantDAO.deleteIfUnused(em, variantId);
            }
            trans.commit();
        } catch (RuntimeException e) {
            if (trans.isActive()) trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    private static void replaceImages(EntityManager em, String productId, List<ProductImage> images) {
        List<ProductImage> oldImages = em.createQuery(
                "SELECT i FROM ProductImage i WHERE i.productId = :id", ProductImage.class)
                .setParameter("id", productId)
                .getResultList();
        for (ProductImage image : oldImages) {
            em.remove(image);
        }
        em.flush();
        for (ProductImage image : images) {
            em.persist(image);
        }
    }
}
