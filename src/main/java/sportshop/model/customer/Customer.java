package sportshop.model.customer;

import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import sportshop.model.User;
import sportshop.model.cart.Cart;
import sportshop.model.order.Order;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "customers")
@PrimaryKeyJoinColumn(name = "user_id")
public class Customer extends User {

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "customer_favourite_sport", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "sport", length = 100)
    private List<String> favouriteSport;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "customer_favourite_brand", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "brand", length = 100)
    private List<String> favouriteBrand;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @OneToMany(
            mappedBy = "customer",
            fetch = FetchType.LAZY,
            cascade = {CascadeType.PERSIST, CascadeType.MERGE}
    )
    private List<Address> addresses = new ArrayList<>();

    @OneToOne(
            mappedBy = "customer",
            fetch = FetchType.LAZY,
            cascade = {CascadeType.PERSIST, CascadeType.MERGE}
    )
    private Cart cart;

    @OneToMany(mappedBy = "customer", fetch = FetchType.LAZY)
    private List<Order> orders = new ArrayList<>();

    public Customer() {
        super();
        this.favouriteSport = new ArrayList<>();
        this.favouriteBrand = new ArrayList<>();
        this.dateOfBirth = null;
    }

    public Customer(String userId, String email, String passwordHash, String fullName, String phoneNumber,
                    List<String> favouriteSport, List<String> favouriteBrand, LocalDate dateOfBirth) {
        super(userId, email, passwordHash, fullName, phoneNumber);
        setFavouriteSport(favouriteSport);
        setFavouriteBrand(favouriteBrand);
        this.dateOfBirth = dateOfBirth;
    }

    public List<String> getFavouriteSport() { return favouriteSport; }
    public void setFavouriteSport(List<String> favouriteSport) {
        this.favouriteSport = favouriteSport == null ? new ArrayList<>() : favouriteSport;
    }

    public List<String> getFavouriteBrand() { return favouriteBrand; }
    public void setFavouriteBrand(List<String> favouriteBrand) {
        this.favouriteBrand = favouriteBrand == null ? new ArrayList<>() : favouriteBrand;
    }

    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }

    public List<Address> getAddresses() { return addresses; }
    public void setAddresses(List<Address> addresses) {
        this.addresses = addresses == null ? new ArrayList<>() : addresses;
    }

    public void addAddress(Address address) {
        if (address != null) {
            this.addresses.add(address);
            address.setCustomer(this);
        }
    }

    public Cart getCart() { return cart; }
    public void setCart(Cart cart) { this.cart = cart; }

    public List<Order> getOrders() { return orders; }
    public void setOrders(List<Order> orders) {
        this.orders = orders == null ? new ArrayList<>() : orders;
    }
}
