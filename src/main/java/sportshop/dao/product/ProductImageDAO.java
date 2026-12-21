package sportshop.dao.product;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import sportshop.model.product.ProductImage;
import sportshop.util.DBUtil;

import java.util.List;

public class ProductImageDAO {
    public static void insert(ProductImage image) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            em.persist(image);
            trans.commit();
        } catch (RuntimeException e) {
            if (trans.isActive()) trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public static void update(ProductImage image) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            em.merge(image);
            trans.commit();
        } catch (RuntimeException e) {
            if (trans.isActive()) trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public static boolean delete(ProductImage image) {
        if (image == null) {
            return false;
        }
        return delete(image.getImageId());
    }

    public static boolean delete(String imageId) {
        if (imageId == null || imageId.trim().isEmpty()) {
            return false;
        }
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            ProductImage img = em.find(ProductImage.class, imageId);
            if (img == null) {
                trans.rollback();
                return false;
            }
            em.remove(img);
            trans.commit();
            return true;
        } catch (RuntimeException e) {
            if (trans.isActive()) trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public static ProductImage findById(String id) {
        if (id == null || id.trim().isEmpty()) {
            return null;
        }
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            return em.find(ProductImage.class, id);
        } finally {
            em.close();
        }
    }

    public static List<ProductImage> findByProductId(String productId) {
        if (productId == null || productId.trim().isEmpty()) {
            return List.of();
        }
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            return em.createQuery(
                            "SELECT i FROM ProductImage i LEFT JOIN FETCH i.variant WHERE i.productId = :productId ORDER BY i.imageId",
                            ProductImage.class)
                    .setParameter("productId", productId)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public static List<ProductImage> findByVariantId(String variantId) {
        if (variantId == null || variantId.trim().isEmpty()) {
            return List.of();
        }
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            return em.createQuery(
                            "SELECT i FROM ProductImage i WHERE i.variant.variantId = :variantId",
                            ProductImage.class)
                    .setParameter("variantId", variantId)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public static ProductImage findThumbnail(String productId) {
        if (productId == null || productId.trim().isEmpty()) {
            return null;
        }
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            List<ProductImage> list = em.createQuery(
                            "SELECT i FROM ProductImage i WHERE i.productId = :productId AND i.thumbnail = true",
                            ProductImage.class)
                    .setParameter("productId", productId)
                    .setMaxResults(1)
                    .getResultList();
            return list.isEmpty() ? null : list.get(0);
        } finally {
            em.close();
        }
    }

    public static List<ProductImage> findByProductIdWithVariant(String productId) {
        if (productId == null || productId.trim().isEmpty()) {
            return List.of();
        }
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            return em.createQuery(
                            "SELECT i FROM ProductImage i " +
                                    "LEFT JOIN FETCH i.variant " +
                                    "WHERE i.productId = :productId ORDER BY i.imageId",
                            ProductImage.class)
                    .setParameter("productId", productId)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public static List<ProductImage> findByProductIdsWithVariant(List<String> productIds) {
        if (productIds == null || productIds.isEmpty()) {
            return List.of();
        }
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            return em.createQuery(
                            "SELECT i FROM ProductImage i " +
                                    "LEFT JOIN FETCH i.variant " +
                                    "WHERE i.productId IN :ids ORDER BY i.imageId",
                            ProductImage.class)
                    .setParameter("ids", productIds)
                    .getResultList();
        } finally {
            em.close();
        }
    }
}
