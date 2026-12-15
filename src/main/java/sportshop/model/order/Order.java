package sportshop.model.order;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Order implements Serializable {
    private String couponId;
    private String customerId;
    private String orderId;
    private String addressId;
    private List<OrderItem> orderItems;
    private double totalAmount;
    private String status;
    private String note;

    public Order() {
        this.orderId = "";
        this.addressId = "";
        this.orderItems = new ArrayList<>();
        this.totalAmount = 0;
        this.status = "";
        this.note = "";
    }

    public Order(String orderId, String addressId, List<OrderItem> orderItems,
                 double totalAmount, String status, String note) {
        this.orderId = orderId;
        this.addressId = addressId;
        setOrderItems(orderItems);
        this.totalAmount = totalAmount;
        this.status = status;
        this.note = note;
    }

    public String getOrderId() { return this.orderId; }
    public String getAddressId() { return this.addressId; }
    public List<OrderItem> getOrderItems() { return this.orderItems; }
    public double getTotalAmount() { return this.totalAmount; }
    public String getStatus() { return this.status; }
    public String getNote() { return this.note; }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public void setAddressId(String addressId) {
        this.addressId = addressId;
    }

    public void addOrderItem(OrderItem orderItem) {
        this.orderItems.add(orderItem);
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public String getCouponId() {
        return couponId;
    }

    public void setCouponId(String couponId) {
        this.couponId = couponId;
    }

    public void setOrderItems(List<OrderItem> orderItems) {
        this.orderItems = orderItems == null ? new ArrayList<>() : orderItems;
    }
}
