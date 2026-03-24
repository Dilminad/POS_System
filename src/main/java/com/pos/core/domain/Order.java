package com.pos.core.domain;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Order {
    private int id;
    private Date orderDate;
    private double totalAmount;
    private List<OrderDetail> details;

    public Order(int id, Date orderDate) {
        this.id = id;
        this.orderDate = orderDate;
        this.details = new ArrayList<>();
        this.totalAmount = 0.0;
    }

    public Order() {
        this.details = new ArrayList<>();
        this.totalAmount = 0.0;
    }

    public void addDetail(OrderDetail detail) {
        this.details.add(detail);
        calculateTotal();
    }

    public void calculateTotal() {
        this.totalAmount = details.stream().mapToDouble(OrderDetail::getSubTotal).sum();
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Date getOrderDate() { return orderDate; }
    public void setOrderDate(Date orderDate) { this.orderDate = orderDate; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public List<OrderDetail> getDetails() { return details; }
    public void setDetails(List<OrderDetail> details) { 
        this.details = details; 
        calculateTotal();
    }
}
