package sportshop.model.order;

import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import sportshop.model.customer.Address;
import sportshop.model.customer.Customer;

@Entity
@Table(name = "orders")
public class Order implements Serializable {

    @Id
    @Column(name = "order_id")
    private String orderId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "coupon_id")
    private Coupon coupon;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private Customer customer;

    @Column(name = "address_id", length = 50)
    private String addressId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @OneToOne(mappedBy = "order", fetch = FetchType.LAZY)
    private Payment payment;

    @OneToMany(
            mappedBy = "order",
            fetch = FetchType.LAZY,
            cascade = {
                    CascadeType.PERSIST,
                    CascadeType.MERGE
            },
            orphanRemoval = false
    )
    private List<OrderItem> orderItems = new ArrayList<>();

    @Column(name = "total_amount", nullable = false)
    private BigDecimal totalAmount;

    @Column(name = "status")
    private String status;

    @Column(name = "note")
    private String note;

    public Order() {
        orderId = "";
        coupon = null;
        customer = null;
        totalAmount = BigDecimal.ZERO;
        status = "";
        note = "";
    }

    public Order(String orderId, Coupon coupon,
                 Customer customer, Address address,
                 List<OrderItem> orderItems,
                 BigDecimal totalAmount,
                 String status, String note) {

        this.orderId = orderId;
        this.coupon = coupon;
        this.customer = customer;
        this.addressId = address == null ? null : address.getAddressId();
        if (orderItems != null) {
            orderItems.forEach(this::addOrderItem);
        }
        this.totalAmount = totalAmount;
        this.status = status;
        this.note = note;
    }

    @PrePersist
    private void initializeCreatedAt() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public Coupon getCoupon() {
        return coupon;
    }

    public void setCoupon(Coupon coupon) {
        this.coupon = coupon;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }


    public String getAddressId() {
        return addressId;
    }

    public void setAddressId(String addressId) {
        this.addressId = addressId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public Payment getPayment() {
        return payment;
    }

    public void setPayment(Payment payment) {
        if (this.payment == payment) return;
        Payment previous = this.payment;
        this.payment = payment;
        if (previous != null && previous.getOrder() == this) {
            previous.setOrder(null);
        }
        if (payment != null && payment.getOrder() != this) {
            payment.setOrder(this);
        }
    }

    public void addOrderItem(OrderItem item) {
        item.setOrder(this);
        orderItems.add(item);
    }

    public List<OrderItem> getOrderItems() {
        return orderItems;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
