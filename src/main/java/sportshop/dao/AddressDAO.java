package sportshop.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import sportshop.model.customer.Address;
import sportshop.util.DBUtil;

import java.util.List;

public class AddressDAO {

    public Address insert(Address address) {
        EntityManager em = DBUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            insert(em, address);
            tx.commit();
            return address;
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public Address insert(EntityManager em, Address address) {
        if (address != null && Boolean.TRUE.equals(address.getIsDefault()) && address.getCustomer() != null) {
            clearDefaultForCustomer(em, address.getCustomer().getUserId());
        }
        em.persist(address);
        return address;
    }

    public Address update(Address address) {
        EntityManager em = DBUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Address updated = update(em, address);
            tx.commit();
            return updated;
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public Address update(EntityManager em, Address address) {
        if (address != null && Boolean.TRUE.equals(address.getIsDefault()) && address.getCustomer() != null) {
            clearDefaultForCustomer(em, address.getCustomer().getUserId());
        }
        return em.merge(address);
    }

    /**
     * Xóa Address nếu không bị Order nào tham chiếu (addressId).
     */
    public boolean delete(String addressId) {
        EntityManager em = DBUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            boolean deleted = delete(em, addressId);
            tx.commit();
            return deleted;
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public boolean delete(EntityManager em, String addressId) {
        if (addressId == null) {
            return false;
        }
        Address address = em.find(Address.class, addressId);
        if (address == null) {
            return false;
        }
        Long orderRefCount = em.createQuery(
                        "SELECT COUNT(o) FROM Order o WHERE o.addressId = :addressId", Long.class)
                .setParameter("addressId", addressId)
                .getSingleResult();
        if (orderRefCount > 0) {
            return false;
        }
        em.remove(address);
        return true;
    }

    public Address findById(String addressId) {
        try (EntityManager em = DBUtil.getEntityManager()) {
            return findById(em, addressId);
        }
    }

    public Address findById(EntityManager em, String addressId) {
        if (addressId == null) {
            return null;
        }
        return em.find(Address.class, addressId);
    }

    public List<Address> findByCustomerId(String customerId) {
        try (EntityManager em = DBUtil.getEntityManager()) {
            return findByCustomerId(em, customerId);
        }
    }

    public List<Address> findByCustomerId(EntityManager em, String customerId) {
        return em.createQuery(
                        "SELECT a FROM Address a WHERE a.customer.userId = :customerId ORDER BY a.isDefault DESC",
                        Address.class)
                .setParameter("customerId", customerId)
                .getResultList();
    }

    public Address findDefaultAddress(String customerId) {
        try (EntityManager em = DBUtil.getEntityManager()) {
            return findDefaultAddress(em, customerId);
        }
    }

    public Address findDefaultAddress(EntityManager em, String customerId) {
        return em.createQuery(
                        "SELECT a FROM Address a WHERE a.customer.userId = :customerId AND a.isDefault = true",
                        Address.class)
                .setParameter("customerId", customerId)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }

    public boolean setDefaultAddress(String customerId, String addressId) {
        EntityManager em = DBUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            boolean updated = setDefaultAddress(em, customerId, addressId);
            tx.commit();
            return updated;
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public boolean setDefaultAddress(EntityManager em, String customerId, String addressId) {
        if (customerId == null || addressId == null) {
            return false;
        }
        Address target = em.find(Address.class, addressId);
        if (target == null || target.getCustomer() == null || !customerId.equals(target.getCustomer().getUserId())) {
            return false;
        }
        clearDefaultForCustomer(em, customerId);
        target.setIsDefault(true);
        em.merge(target);
        return true;
    }

    private void clearDefaultForCustomer(EntityManager em, String customerId) {
        em.createQuery("UPDATE Address a SET a.isDefault = false WHERE a.customer.userId = :customerId")
                .setParameter("customerId", customerId)
                .executeUpdate();
    }
}