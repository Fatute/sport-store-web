package sportshop.model.order;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Table(name = "payments", uniqueConstraints =
        @UniqueConstraint(name = "uq_payments_order", columnNames = "order_id"))
public class Payment implements Serializable {
    @Id
    @Column(name = "payment_id")
    private String paymentId;

    @Column(name = "order_id", nullable = false)
    private String orderId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", insertable = false, updatable = false,
            nullable = false, foreignKey = @ForeignKey(name = "fk_payments_order"))
    private Order order;

    @Column(name = "payment_method")
    private String paymentMethod;

    @Column(name = "payment_status")
    private String paymentStatus;

    @Column(name = "paid_at")
    private LocalDateTime paidAt;

    public Payment() {
        this.paymentId = "";
        this.orderId = "";
        this.paymentMethod = "";
        this.paymentStatus = "";
        this.paidAt = null;
    }

    public Payment(String paymentId, String orderId, String paymentMethod,
                   String paymentStatus, LocalDateTime paidAt) {
        this.paymentId = paymentId;
        this.orderId = orderId;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = paymentStatus;
        this.paidAt = paidAt;
    }

    public String getPaymentId() { return this.paymentId; }
    public Order getOrder() { return order; }
    public String getPaymentMethod() { return this.paymentMethod; }
    public String getPaymentStatus() { return this.paymentStatus; }
    public LocalDateTime getPaidAt() { return this.paidAt; }

    public void setOrder(Order order) {
        Order previous = this.order;
        this.order = order;
        this.orderId = order == null ? null : order.getOrderId();
        if (previous != null && previous != order && previous.getPayment() == this) {
            previous.setPayment(null);
        }
        if (order != null && order.getPayment() != this) {
            order.setPayment(this);
        }
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public void setPaidAt(LocalDateTime paidAt) {
        this.paidAt = paidAt;
    }
}
