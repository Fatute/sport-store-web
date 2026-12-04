package com.example.sportshop.model.order;

import java.io.Serializable;
import java.util.ArrayList;

public class Order implements Serializable {
    private String orderId;
    private String addressId;
    private ArrayList<OrderItem> orderItems;
    private double totalAmount;
    private String status;
    private String note;

    public Order() {
        this.orderId = "";
        this.addressId = "";
        this.orderItems = new ArrayList<OrderItem>();
        this.totalAmount = 0;
        this.status = "";
        this.note = "";
    }

    public Order(String orderId, String addressId, ArrayList<OrderItem> orderItems,
                 double totalAmount, String status, String note) {
        this.orderId = orderId;
        this.addressId = addressId;
        this.orderItems = orderItems;
        this.totalAmount = totalAmount;
        this.status = status;
        this.note = note;
    }

    public String getOrderId() { return this.orderId; }
    public String getAddressId() { return this.addressId; }
    public ArrayList<OrderItem> getOrderItems() { return this.orderItems; }
    public double getToTalAmount() { return this.totalAmount; }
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

    public void setToTalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setNote(String note) {
        this.note = note;
    }

}
