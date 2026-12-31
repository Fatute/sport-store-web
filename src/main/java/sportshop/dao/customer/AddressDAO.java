package sportshop.dao.customer;

import jakarta.persistence.EntityTransaction;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import sportshop.model.customer.Address;
import sportshop.util.DBUtil;

import java.util.List;

public class AddressDAO {

    public static void insert(Address address) { save(address, true); }
    public static void update(Address address) { save(address, false); }

    private static void save(Address address, boolean insert) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            if (Boolean.TRUE.equals(address.getIsDefault()))
                clearOthers(em, address.getCustomer().getUserId(), address.getAddressId());
            if (insert) em.persist(address);
            else em.merge(address);
            trans.commit();
        } catch (RuntimeException e) {
            if (trans.isActive()) trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    private static void clearOthers(EntityManager em, String customerId, String addressId) {
        em.createQuery("UPDATE Address a SET a.isDefault = false WHERE a.customer.userId = :uid "
                + "AND a.addressId <> :id AND a.isDefault = true")
                .setParameter("uid", customerId).setParameter("id", addressId).executeUpdate();
    }

    public static boolean delete(String addressId) {
        if (addressId == null) return false;
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            Address address = em.find(Address.class, addressId, LockModeType.PESSIMISTIC_WRITE);
            if (address == null || !em.createQuery("SELECT o.orderId FROM Order o WHERE o.address.addressId = :id")
                        .setParameter("id", addressId).setMaxResults(1).getResultList().isEmpty()) {
                trans.rollback();
                return false;
            }
            em.remove(address);
            trans.commit();
            return true;
        } catch (RuntimeException e) {
            if (trans.isActive()) trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public static Address findById(String addressId) {
        if (addressId == null) return null;
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            return em.createQuery("SELECT a FROM Address a JOIN FETCH a.customer WHERE a.addressId = :id", Address.class)
                    .setParameter("id", addressId).getResultStream().findFirst().orElse(null);
        }
    }

    public static List<Address> findByCustomerId(String customerId) {
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            return em.createQuery(
                            "SELECT a FROM Address a WHERE a.customer.userId = :customerId ORDER BY a.isDefault DESC",
                            Address.class)
                    .setParameter("customerId", customerId)
                    .getResultList();
        }
    }

    public static Address findDefaultAddress(String customerId) {
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            return em.createQuery(
                            "SELECT a FROM Address a WHERE a.customer.userId = :customerId AND a.isDefault = true",
                            Address.class)
                    .setParameter("customerId", customerId)
                    .getResultStream()
                    .findFirst()
                    .orElse(null);
        }
    }

    public static boolean setDefaultAddress(String customerId, String addressId) {
        if (customerId == null || addressId == null) return false;

        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            Address target = em.find(Address.class, addressId);
            if (target == null || !customerId.equals(target.getCustomer().getUserId())) {
                trans.rollback();
                return false;
            }
            clearOthers(em, customerId, addressId);
            target.setIsDefault(true);
            trans.commit();
            return true;
        } catch (RuntimeException e) {
            if (trans.isActive()) trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public static boolean isUsedInOrder(String addressId) {
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            return !em.createQuery(
                            "SELECT o.orderId FROM Order o WHERE o.address.addressId = :id")
                    .setParameter("id", addressId)
                    .setMaxResults(1)
                    .getResultList()
                    .isEmpty();
        }
    }
}
