package sportshop.dao.product;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;
import sportshop.model.product.Product;
import sportshop.model.product.ProductImage;
import sportshop.model.product.ProductVariant;
import jakarta.persistence.LockModeType;
import sportshop.util.DBUtil;

import java.util.List;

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
