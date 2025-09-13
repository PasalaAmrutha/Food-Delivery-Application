package com.projectfood.entity;

import jakarta.persistence.*;


@Entity
@Table(name = "delivery_boys")
public class DeliveryBoy {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String phone;
    private Boolean availability;

    @OneToOne(mappedBy = "assignedDeliveryBoy")
    private Order assignedOrder;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public Boolean getAvailability() { return availability; }
    public void setAvailability(Boolean availability) { this.availability = availability; }

    public Order getAssignedOrder() { return assignedOrder; }
    public void setAssignedOrder(Order assignedOrder) { this.assignedOrder = assignedOrder; }
}