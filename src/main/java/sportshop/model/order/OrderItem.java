package sportshop.model.order;

import java.io.Serializable;

public class OrderItem implements Serializable {
    private String orderId;
    private String orderItemId;
    private String variantId;
    private int quantity;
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

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }
}
