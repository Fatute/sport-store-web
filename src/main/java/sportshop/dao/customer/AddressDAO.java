package sportshop.dao.customer;

import jakarta.persistence.EntityManager;
import static sportshop.dao.DaoSupport.*;
import sportshop.model.customer.Address;
import sportshop.util.DBUtil;

import java.util.List;

public class AddressDAO {

    public void insert(Address address) { save(address, true); }
    public void update(Address address) { save(address, false); }

    private void save(Address address, boolean insert) {
        write(em -> {
            if (Boolean.TRUE.equals(address.getIsDefault()))
                clearOthers(em, address.getCustomer().getUserId(), address.getAddressId());
            if (insert) em.persist(address);
            else em.merge(address);
            return null;
        });
    }

    private void clearOthers(EntityManager em, String customerId, String addressId) {
        em.createQuery("UPDATE Address a SET a.isDefault = false WHERE a.customer.userId = :uid "
                + "AND a.addressId <> :id AND a.isDefault = true")
                .setParameter("uid", customerId).setParameter("id", addressId).executeUpdate();
    }

    public boolean delete(String addressId) {
        if (addressId == null) return false;
        return write(em -> {
            Address address = em.find(Address.class, addressId);
            if (address == null || exists(em, "SELECT o.orderId FROM Order o WHERE o.addressId = :id", addressId))
                return false;
            em.remove(address);
            return true;
        });
    }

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

        return write(em -> {
            Address target = em.find(Address.class, addressId);
            if (target == null || !customerId.equals(target.getCustomer().getUserId())) return false;
            clearOthers(em, customerId, addressId);
            target.setIsDefault(true);
            return true;
        });
    }
}
