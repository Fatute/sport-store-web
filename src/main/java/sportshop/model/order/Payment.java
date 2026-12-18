package sportshop.model.order;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Table(name = "payments")
public class Payment implements Serializable {
    @Id
    @Column(name = "payment_id")
    private String paymentId;

    @Column(name = "order_id")
    private String orderId;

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
    public String getPaymentMethod() { return this.paymentMethod; }
    public String getTransactionCode() { return this.transactionCode; }
    public String getPaymentStatus() { return this.paymentStatus; }
    public LocalDateTime getPaidAt() { return this.paidAt; }

    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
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
