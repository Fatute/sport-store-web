package sportshop.dao.customer;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import sportshop.model.customer.Address;
import sportshop.util.DBUtil;

import java.util.List;

public class AddressDAO {

    public void insert(Address address) {
        EntityTransaction tx = null;
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            tx = em.getTransaction();
            tx.begin();
            em.persist(address);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw new RuntimeException("Lỗi khi thêm Address: " + e.getMessage(), e);
        }
    }

    public void update(Address address) {
        EntityTransaction tx = null;
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            tx = em.getTransaction();
            tx.begin();
            em.merge(address);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw new RuntimeException("Lỗi khi cập nhật Address: " + e.getMessage(), e);
        }
    }

//    /**
//     * Xóa Address nếu không bị Order nào tham chiếu (addressId).
//     */
//    public boolean delete(String addressId) {
//        if (addressId == null) return false;
//
//        EntityTransaction tx = null;
//        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
//            tx = em.getTransaction();
//            tx.begin();
//
//            Address address = em.find(Address.class, addressId);
//            if (address == null) {
//                tx.commit();
//                return false;
//            }
//
//            Long orderRefCount = em.createQuery(
//                            "SELECT COUNT(o) FROM Order o WHERE o.addressId = :addressId", Long.class)
//                    .setParameter("addressId", addressId)
//                    .getSingleResult();
//            if (orderRefCount > 0) {
//                tx.commit();
//                return false;
//            }
//
//            em.remove(address);
//            tx.commit();
//            return true;
//        } catch (RuntimeException e) {
//            if (tx != null && tx.isActive()) tx.rollback();
//            throw e;
//        }
//    }

    public Address findById(String addressId) {
        if (addressId == null) return null;
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            return em.find(Address.class, addressId);
        }
    }

    public List<Address> findByCustomerId(String customerId) {
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            return em.createQuery(
                            "SELECT a FROM Address a WHERE a.customer.userId = :customerId ORDER BY a.isDefault DESC",
                            Address.class)
                    .setParameter("customerId", customerId)
                    .getResultList();
        }
    }

    public Address findDefaultAddress(String customerId) {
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

    public boolean setDefaultAddress(String customerId, String addressId) {
        if (customerId == null || addressId == null) return false;

        EntityTransaction tx = null;
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            tx = em.getTransaction();
            tx.begin();

            Address target = em.find(Address.class, addressId);
            if (target == null || target.getCustomer() == null || !customerId.equals(target.getCustomer().getUserId())) {
                tx.commit();
                return false;
            }

            em.createQuery("UPDATE Address a SET a.isDefault = false WHERE a.customer.userId = :customerId")
                    .setParameter("customerId", customerId)
                    .executeUpdate();

            target.setIsDefault(true);
            em.merge(target);
            tx.commit();
            return true;
        } catch (RuntimeException e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw e;
        }
    }
}