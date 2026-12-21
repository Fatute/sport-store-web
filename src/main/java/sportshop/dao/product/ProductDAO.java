package sportshop.dao.product;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;
import sportshop.model.product.Brand;
import sportshop.model.product.Category;
import sportshop.model.product.Product;
import sportshop.model.product.ProductImage;
import sportshop.model.product.ProductVariant;
import sportshop.util.DBUtil;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;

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
        Map<String, Object> params = new LinkedHashMap<>();
        String where = buildFilterWhere(activeOnly, keyword, categoryId, brandId, minPrice, maxPrice, params);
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
        if (page < 1) {
            page = 1;
        }
        if (size <= 0) {
            return List.of();
        }
        Map<String, Object> params = new LinkedHashMap<>();
        String where = buildFilterWhere(activeOnly, keyword, categoryId, brandId, minPrice, maxPrice, params);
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

    // Lưu sản phẩm, biến thể và ảnh trong cùng một giao dịch (theo mẫu PaymentDAO.confirmCodAndCompleteOrder)
    public static void createWithDetails(Product product, String categoryId, String brandId,
                                         List<ProductVariant> variants, List<ProductImage> images,
                                         Map<String, String> imageSkuByImageId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            Category category = requireCategory(em, categoryId);
            Brand brand = requireBrand(em, brandId);
            product.setCategory(category);
            product.setBrand(brand);
            em.persist(product);

            Map<String, ProductVariant> savedBySku = new HashMap<>();
            for (ProductVariant v : variants) {
                ensureSkuAvailable(em, v.getSku(), null);
                v.setProduct(product);
                em.persist(v);
                savedBySku.put(v.getSku().toLowerCase(Locale.ROOT), v);
            }

            if (images != null) {
                for (ProductImage img : images) {
                    String sku = imageSkuByImageId != null ? imageSkuByImageId.get(img.getImageId()) : null;
                    img.setProductId(product.getProductId());
                    img.setVariant(resolveImageVariantBySku(sku, savedBySku));
                    em.persist(img);
                }
            }

            trans.commit();
        } catch (RuntimeException e) {
            if (trans.isActive()) trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    // Cập nhật sản phẩm, biến thể và ảnh trong cùng một giao dịch; giữ biến thể đã có lịch sử
    public static void updateWithDetails(String productId, String productName, String gender, Double basePrice,
                                         String categoryId, String brandId,
                                         List<ProductVariant> variants, List<ProductImage> images,
                                         Map<String, String> imageSkuByImageId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            Product product = em.find(Product.class, productId);
            if (product == null) {
                throw new NoSuchElementException("Không tìm thấy sản phẩm: " + productId);
            }

            Category category = requireCategory(em, categoryId);
            Brand brand = requireBrand(em, brandId);

            product.setProductName(productName);
            if (gender != null) {
                product.setGender(gender);
            }
            product.setBasePrice(basePrice);
            product.setCategory(category);
            product.setBrand(brand);

            List<ProductVariant> existingVariants = em.createQuery(
                            "SELECT v FROM ProductVariant v WHERE v.product.productId = :id",
                            ProductVariant.class)
                    .setParameter("id", productId)
                    .getResultList();

            Map<String, ProductVariant> existingById = new HashMap<>();
            for (ProductVariant ev : existingVariants) {
                existingById.put(ev.getVariantId(), ev);
            }

            Map<String, ProductVariant> activeBySku = new HashMap<>();
            Set<String> keptVariantIds = new HashSet<>();

            if (variants != null) {
                Set<String> requestedPairs = new HashSet<>();
                for (ProductVariant reqVar : variants) {
                    String sku = reqVar.getSku();
                    String requestedId = reqVar.getVariantId();
                    requestedPairs.add(pairKey(reqVar.getColor(), reqVar.getSize()));

                    if (requestedId != null && existingById.containsKey(requestedId)) {
                        ProductVariant existing = existingById.get(requestedId);
                        ensureSkuAvailable(em, sku, requestedId);
                        existing.setSku(sku);
                        existing.setSize(reqVar.getSize());
                        existing.setColor(reqVar.getColor());
                        existing.setPrice(reqVar.getPrice());
                        keptVariantIds.add(requestedId);
                        activeBySku.put(sku.toLowerCase(Locale.ROOT), existing);
                    } else if (isAssignedToOtherProduct(em, requestedId)) {
                        throw new IllegalArgumentException("Biến thể không thuộc sản phẩm: " + requestedId);
                    } else {
                        ensureSkuAvailable(em, sku, null);
                        reqVar.setProduct(product);
                        em.persist(reqVar);
                        keptVariantIds.add(reqVar.getVariantId());
                        activeBySku.put(sku.toLowerCase(Locale.ROOT), reqVar);
                    }
                }

                for (ProductVariant ev : existingVariants) {
                    if (keptVariantIds.contains(ev.getVariantId())) {
                        continue;
                    }
                    if (hasVariantHistory(em, ev.getVariantId())) {
                        if (requestedPairs.contains(pairKey(ev.getColor(), ev.getSize()))) {
                            throw new IllegalStateException(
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

            if (images != null) {
                List<ProductImage> existingImages = em.createQuery(
                                "SELECT i FROM ProductImage i WHERE i.productId = :id",
                                ProductImage.class)
                        .setParameter("id", productId)
                        .getResultList();
                for (ProductImage ei : existingImages) {
                    em.remove(ei);
                }
                em.flush();

                for (ProductImage img : images) {
                    String sku = imageSkuByImageId != null ? imageSkuByImageId.get(img.getImageId()) : null;
                    img.setProductId(productId);
                    img.setVariant(resolveImageVariantBySku(sku, activeBySku));
                    em.persist(img);
                }
            }

            em.flush();

            if (variants != null) {
                for (ProductVariant ev : existingVariants) {
                    if (!keptVariantIds.contains(ev.getVariantId())
                            && !hasVariantHistory(em, ev.getVariantId())
                            && !exists(em, "SELECT i.imageId FROM ProductImage i WHERE i.variant.variantId = :id",
                            ev.getVariantId())) {
                        em.remove(ev);
                    }
                }
            }

            trans.commit();
        } catch (RuntimeException e) {
            if (trans.isActive()) trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    private static String buildFilterWhere(boolean activeOnly, String keyword, String categoryId,
                                           String brandId, Double minPrice, Double maxPrice,
                                           Map<String, Object> params) {
        StringBuilder where = new StringBuilder(" WHERE 1 = 1");
        if (activeOnly) {
            where.append(" AND p.active = true");
        }
        if (keyword != null && !keyword.isBlank()) {
            where.append(" AND LOWER(p.productName) LIKE :keyword");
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

    private static Category requireCategory(EntityManager em, String categoryId) {
        Category category = em.find(Category.class, categoryId);
        if (category == null) {
            throw new NoSuchElementException("Không tìm thấy danh mục: " + categoryId);
        }
        return category;
    }

    private static Brand requireBrand(EntityManager em, String brandId) {
        Brand brand = em.find(Brand.class, brandId);
        if (brand == null) {
            throw new NoSuchElementException("Không tìm thấy thương hiệu: " + brandId);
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
                throw new IllegalStateException("SKU đã tồn tại: " + sku);
            }
        }
    }

    private static boolean isAssignedToOtherProduct(EntityManager em, String variantId) {
        return variantId != null && !variantId.isBlank() && em.find(ProductVariant.class, variantId) != null;
    }

    private static ProductVariant resolveImageVariantBySku(String sku, Map<String, ProductVariant> bySku) {
        if (sku == null || sku.isBlank()) {
            return null;
        }
        ProductVariant v = bySku.get(sku.trim().toLowerCase(Locale.ROOT));
        if (v == null) {
            throw new IllegalArgumentException("Ảnh tham chiếu SKU không thuộc sản phẩm: " + sku);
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

    private static String pairKey(String color, String size) {
        return color.trim().toLowerCase(Locale.ROOT) + "|" + size.trim().toLowerCase(Locale.ROOT);
    }
}
