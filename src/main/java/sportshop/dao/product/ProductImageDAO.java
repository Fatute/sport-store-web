package sportshop.dao.product;

import jakarta.persistence.EntityManager;
import sportshop.model.product.ProductImage;
import sportshop.util.DBUtil;

import java.util.List;

public class ProductImageDAO {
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
