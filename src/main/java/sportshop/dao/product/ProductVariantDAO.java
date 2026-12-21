package sportshop.dao.product;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import sportshop.model.product.ProductVariant;
import sportshop.util.DBUtil;

import java.util.List;
import java.util.Locale;
import jakarta.persistence.LockModeType;

public class ProductVariantDAO {
    public static void insert(ProductVariant variant) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            em.persist(variant);
            trans.commit();
        } catch (RuntimeException e) {
            if (trans.isActive()) trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public static void update(ProductVariant variant) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            em.merge(variant);
            trans.commit();
        } catch (RuntimeException e) {
            if (trans.isActive()) trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public static boolean delete(ProductVariant variant) {
        if (variant == null) {
            return false;
        }
        return delete(variant.getVariantId());
    }

    public static boolean delete(String variantId) {
        if (variantId == null || variantId.trim().isEmpty()) {
            return false;
        }
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            ProductVariant v = em.find(ProductVariant.class, variantId);
            if (v == null) {
                trans.rollback();
                return false;
            }
            Long imageCount = em.createQuery(
                            "SELECT COUNT(i) FROM ProductImage i WHERE i.variant.variantId = :variantId", Long.class)
                    .setParameter("variantId", variantId)
                    .getSingleResult();
            if (imageCount > 0
                    || !em.createQuery("SELECT c.quantity FROM CartItem c WHERE c.id.variantId = :id")
                        .setParameter("id", variantId).setMaxResults(1).getResultList().isEmpty()
                    || !em.createQuery("SELECT o.orderItemId FROM OrderItem o WHERE o.variantId = :id")
                        .setParameter("id", variantId).setMaxResults(1).getResultList().isEmpty()
                    || !em.createQuery("SELECT i.logId FROM InventoryLog i WHERE i.variantId = :id")
                        .setParameter("id", variantId).setMaxResults(1).getResultList().isEmpty()) {
                trans.rollback();
                return false;
            }
            em.remove(v);
            trans.commit();
            return true;
        } catch (RuntimeException e) {
            if (trans.isActive()) trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public static ProductVariant findById(String id) {
        if (id == null || id.trim().isEmpty()) {
            return null;
        }
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            return em.find(ProductVariant.class, id);
        } finally {
            em.close();
        }
    }

    public static List<ProductVariant> findByProductId(String productId) {
        if (productId == null || productId.trim().isEmpty()) {
            return List.of();
        }
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            return em.createQuery(
                            "SELECT v FROM ProductVariant v WHERE v.product.productId = :productId ORDER BY v.variantId",
                            ProductVariant.class)
                    .setParameter("productId", productId)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public static ProductVariant findBySku(String sku) {
        if (sku == null || sku.trim().isEmpty()) {
            return null;
        }
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            List<ProductVariant> list = em.createQuery(
                            "SELECT v FROM ProductVariant v WHERE v.sku = :sku", ProductVariant.class)
                    .setParameter("sku", sku)
                    .getResultList();
            return list.isEmpty() ? null : list.get(0);
        } finally {
            em.close();
        }
    }

    public static ProductVariant findBySizeAndColor(String productId, String size, String color) {
        if (productId == null || productId.trim().isEmpty()
                || size == null || size.trim().isEmpty()
                || color == null || color.trim().isEmpty()) {
            return null;
        }
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            List<ProductVariant> list = em.createQuery(
                            "SELECT v FROM ProductVariant v " +
                                    "WHERE v.product.productId = :productId " +
                                    "AND v.size = :size AND v.color = :color",
                            ProductVariant.class)
                    .setParameter("productId", productId)
                    .setParameter("size", size)
                    .setParameter("color", color)
                    .getResultList();
            return list.isEmpty() ? null : list.get(0);
        } finally {
            em.close();
        }
    }

    public static List<ProductVariant> findBySizeAndColor(String size, String color) {
        if (size == null || size.trim().isEmpty() || color == null || color.trim().isEmpty()) {
            return List.of();
        }
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            return em.createQuery(
                            "SELECT v FROM ProductVariant v WHERE v.size = :size AND v.color = :color",
                            ProductVariant.class)
                    .setParameter("size", size)
                    .setParameter("color", color)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public static ProductVariant findDetailById(String variantId) {
        if (variantId == null || variantId.trim().isEmpty()) {
            return null;
        }
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            List<ProductVariant> list = em.createQuery(
                            "SELECT v FROM ProductVariant v LEFT JOIN FETCH v.product WHERE v.variantId = :id",
                            ProductVariant.class)
                    .setParameter("id", variantId)
                    .getResultList();
            return list.isEmpty() ? null : list.get(0);
        } finally {
            em.close();
        }
    }

    public static List<ProductVariant> findByProductIds(List<String> productIds) {
        if (productIds == null || productIds.isEmpty()) {
            return List.of();
        }
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            return em.createQuery(
                            "SELECT v FROM ProductVariant v " +
                                    "LEFT JOIN FETCH v.product " +
                                    "WHERE v.product.productId IN :ids ORDER BY v.variantId",
                            ProductVariant.class)
                    .setParameter("ids", productIds)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public static List<String> findIdsBySku(String sku) {
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            return em.createQuery(
                            "SELECT v.variantId FROM ProductVariant v WHERE LOWER(v.sku) = :sku",
                            String.class)
                    .setParameter("sku", sku.toLowerCase(Locale.ROOT))
                    .getResultList();
        }
    }

    public static boolean hasHistory(String id) {
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            return hasVariantHistory(em, id);
        }
    }

    static void deleteIfUnused(EntityManager em, String id) {
        ProductVariant variant = em.find(ProductVariant.class, id, LockModeType.PESSIMISTIC_WRITE);
        if (variant != null && !hasVariantHistory(em, id)
                && !exists(em, "SELECT i.imageId FROM ProductImage i WHERE i.variant.variantId = :id", id)) {
            em.remove(variant);
        }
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
}
