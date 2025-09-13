package com.projectfood.entity;

import jakarta.persistence.*;
import java.util.Date;

@Entity
@Table(name = "orders")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;
    private Long restaurantId;

    @Column(length = 1000)
    private String items;

    private Double totalPrice;

    private String status;
    private String paymentMode;
    @Column(name = "refund_status")
    private String refundStatus= "Refund Not initiated yet";

    public String getPaymentMode() {
        return paymentMode;
    }

    public void setPaymentMode(String paymentMode) {
        this.paymentMode = paymentMode;
    }


    @Temporal(TemporalType.TIMESTAMP)
    private Date createdAt;

    @OneToOne
    @JoinColumn(name = "assigned_delivery_boy_id")
    private DeliveryBoy assignedDeliveryBoy;

    public Order() {
        this.createdAt = new Date();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Long getRestaurantId() { return restaurantId; }
    public void setRestaurantId(Long restaurantId) { this.restaurantId = restaurantId; }

    public String getItems() { return items; }
    public void setItems(String items) { this.items = items; }

    public Double getTotalPrice() { return totalPrice; }
    public void setTotalPrice(Double totalPrice) { this.totalPrice = totalPrice; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    // getter
    public String getRefundStatus() {
        return refundStatus;
    }

    // setter
    public void setRefundStatus(String refundStatus) {
        this.refundStatus = refundStatus;
    }
    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public DeliveryBoy getAssignedDeliveryBoy() { return assignedDeliveryBoy; }
    public void setAssignedDeliveryBoy(DeliveryBoy assignedDeliveryBoy) { this.assignedDeliveryBoy = assignedDeliveryBoy; }
}