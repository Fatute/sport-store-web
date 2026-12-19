package sportshop.dao.product;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;
import sportshop.model.product.Brand;
import sportshop.util.DBUtil;

import java.util.List;

public class BrandDAO {
    public static void insert(Brand brand) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            em.persist(brand);
            trans.commit();
        } catch (RuntimeException e) {
            if (trans.isActive()) trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public static void update(Brand brand) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            em.merge(brand);
            trans.commit();
        } catch (RuntimeException e) {
            if (trans.isActive()) trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public static boolean delete(Brand brand) {
        if (brand == null) {
            return false;
        }
        return delete(brand.getBrandId());
    }

    public static boolean delete(String brandId) {
        if (brandId == null || brandId.trim().isEmpty()) {
            return false;
        }
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            Brand b = em.find(Brand.class, brandId);
            if (b == null) {
                trans.rollback();
                return false;
            }
            Long productCount = em.createQuery(
                            "SELECT COUNT(p) FROM Product p WHERE p.brand.brandId = :brandId", Long.class)
                    .setParameter("brandId", brandId)
                    .getSingleResult();
            if (productCount > 0) {
                trans.rollback();
                return false;
            }
            em.remove(b);
            trans.commit();
            return true;
        } catch (RuntimeException e) {
            if (trans.isActive()) trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public static Brand findById(String id) {
        if (id == null || id.trim().isEmpty()) {
            return null;
        }
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            return em.find(Brand.class, id);
        } finally {
            em.close();
        }
    }

    public static List<Brand> findAll() {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            TypedQuery<Brand> query = em.createQuery("SELECT b FROM Brand b", Brand.class);
            return query.getResultList();
        } finally {
            em.close();
        }
    }
}
