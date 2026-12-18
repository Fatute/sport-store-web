package sportshop.model.order;

import jakarta.persistence.*;

import java.io.Serializable;

@Entity
@Table(name = "order_items")
public class OrderItem implements Serializable {
    @Id
    @Column(name = "order_item_id", nullable = false)
    private String orderItemId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @Column(name = "variant_id", nullable = false)
    private String variantId;

    @Column(name = "quantity", nullable = false)
    private int quantity;

    @Column(name = "unit_price", nullable = false)
    private double unitPrice;

    public OrderItem () {
        this.orderItemId = "";
        this.variantId = "";
        this.quantity = 0;
        this.unitPrice = 0;
    }

    public OrderItem (String orderItemId, String variantId, int quantity, double unitPrice) {
        this.orderItemId = orderItemId;
        this.variantId = variantId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public String getOrderItemId() { return this.orderItemId; }
    public String getVariantId() { return this.variantId; }
    public int getQuantity() { return this.quantity; }
    public double getUnitPrice() { return this.unitPrice; }

    public void setOrderItemId(String orderItemId) {
        this.orderItemId = orderItemId;
    }

    public void setVariantId(String variantId) {
        this.variantId = variantId;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public void setUnitPrice(double unitPrice) {
        this.unitPrice = unitPrice;
    }

    public Order getOrder() { return order; }

    public void setOrder(Order order) { this.order = order; }
}
