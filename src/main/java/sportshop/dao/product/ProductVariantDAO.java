package sportshop.dao.product;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import sportshop.model.product.ProductVariant;
import sportshop.util.DBUtil;

import java.util.List;

public class ProductVariantDAO {
    public static void insert(ProductVariant variant) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            em.persist(variant);
            trans.commit();
        } catch (Exception e) {
            e.printStackTrace();
            if (trans.isActive()) {
                trans.rollback();
            }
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
        } catch (Exception e) {
            e.printStackTrace();
            if (trans.isActive()) {
                trans.rollback();
            }
        } finally {
            em.close();
        }
    }

    // Hàm delete do AI viết - sếp cân nhắc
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
            if (imageCount > 0) {
                trans.rollback();
                return false;
            }
            em.remove(v);
            trans.commit();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            if (trans.isActive()) {
                trans.rollback();
            }
            return false;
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
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            em.close();
        }
    }

    public static List<ProductVariant> findByProductId(String productId) {
        if (productId == null || productId.trim().isEmpty()) {
            return null;
        }
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            return em.createQuery(
                            "SELECT v FROM ProductVariant v WHERE v.product.productId = :productId",
                            ProductVariant.class)
                    .setParameter("productId", productId)
                    .getResultList();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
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
        } catch (Exception e) {
            e.printStackTrace();
            return null;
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
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            em.close();
        }
    }

    public static List<ProductVariant> findBySizeAndColor(String size, String color) {
        if (size == null || size.trim().isEmpty() || color == null || color.trim().isEmpty()) {
            return null;
        }
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            return em.createQuery(
                            "SELECT v FROM ProductVariant v WHERE v.size = :size AND v.color = :color",
                            ProductVariant.class)
                    .setParameter("size", size)
                    .setParameter("color", color)
                    .getResultList();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            em.close();
        }
    }
}
