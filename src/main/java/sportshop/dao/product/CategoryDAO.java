package sportshop.dao.product;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import sportshop.model.product.Category;
import sportshop.util.DBUtil;

import java.util.List;

public class CategoryDAO {
    public static void insert(Category category) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            em.persist(category);
            trans.commit();
        } catch (RuntimeException e) {
            if (trans.isActive()) trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public static void update(Category category) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            em.merge(category);
            trans.commit();
        } catch (RuntimeException e) {
            if (trans.isActive()) trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public static boolean delete(Category category) {
        if (category == null) {
            return false;
        }
        return delete(category.getCategoryId());
    }

    public static boolean delete(String categoryId) {
        if (categoryId == null || categoryId.trim().isEmpty()) {
            return false;
        }
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            Category c = em.find(Category.class, categoryId);
            if (c == null) {
                trans.rollback();
                return false;
            }
            Long productCount = em.createQuery(
                            "SELECT COUNT(p) FROM Product p WHERE p.category.categoryId = :categoryId", Long.class)
                    .setParameter("categoryId", categoryId)
                    .getSingleResult();
            Long childCategoryCount = em.createQuery(
                            "SELECT COUNT(c) FROM Category c WHERE c.parentId = :categoryId", Long.class)
                    .setParameter("categoryId", categoryId)
                    .getSingleResult();
            if (productCount > 0 || childCategoryCount > 0) {
                trans.rollback();
                return false;
            }
            em.remove(c);
            trans.commit();
            return true;
        } catch (RuntimeException e) {
            if (trans.isActive()) trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public static Category findById(String id) {
        if (id == null || id.trim().isEmpty()) {
            return null;
        }
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            return em.find(Category.class, id);
        } finally {
            em.close();
        }
    }

    public static List<Category> findAll() {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            return em.createQuery("SELECT c FROM Category c", Category.class).getResultList();
        } finally {
            em.close();
        }
    }

    public static List<Category> findByParentId(String parentId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            if (parentId == null || parentId.trim().isEmpty()) {
                return em.createQuery(
                                "SELECT c FROM Category c WHERE c.parentId IS NULL OR c.parentId = ''", Category.class)
                        .getResultList();
            }
            return em.createQuery(
                            "SELECT c FROM Category c WHERE c.parentId = :parentId", Category.class)
                    .setParameter("parentId", parentId)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public static Category findBySlug(String slug) {
        if (slug == null || slug.trim().isEmpty()) {
            return null;
        }
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            List<Category> list = em.createQuery(
                            "SELECT c FROM Category c WHERE c.slug = :slug", Category.class)
                    .setParameter("slug", slug)
                    .getResultList();
            return list.isEmpty() ? null : list.get(0);
        } finally {
            em.close();
        }
    }
}
