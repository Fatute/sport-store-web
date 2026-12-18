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

    @Column(name = "transaction_code")
    private String transactionCode;

    @Column(name = "payment_status")
    private String paymentStatus;

    @Column(name = "paid_at")
    private LocalDateTime paidAt;

    public Payment() {
        this.paymentId = "";
        this.orderId = "";
        this.paymentMethod = "";
        this.transactionCode = "";
        this.paymentStatus = "";
        this.paidAt = null;
    }

    public Payment(String paymentId, String orderId, String paymentMethod,
                   String transactionCode, String paymentStatus, LocalDateTime paidAt) {
        this.paymentId = paymentId;
        this.orderId = orderId;
        this.paymentMethod = paymentMethod;
        this.transactionCode = transactionCode;
        this.paymentStatus = paymentStatus;
        this.paidAt = paidAt;
    }

    public String getPaymentId() { return this.paymentId; }
    public String getOrderId() { return this.orderId; }
    public Order getOrder() { return order; }
    public String getPaymentMethod() { return this.paymentMethod; }
    public String getTransactionCode() { return this.transactionCode; }
    public String getPaymentStatus() { return this.paymentStatus; }
    public LocalDateTime getPaidAt() { return this.paidAt; }

    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    public void setOrderId(String orderId) {
        if (order != null && !java.util.Objects.equals(order.getOrderId(), orderId)) {
            setOrder(null);
        }
        this.orderId = orderId;
    }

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

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public void setTransactionCode(String transactionCode) {
        this.transactionCode = transactionCode;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public void setPaidAt(LocalDateTime paidAt) {
        this.paidAt = paidAt;
    }
}
