package com.projectfood.service;

import com.projectfood.entity.DeliveryBoy;
import com.projectfood.entity.Order;
import com.projectfood.repository.DeliveryBoyRepository;
import com.projectfood.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private DeliveryBoyRepository deliveryBoyRepository;

    // Place a new order
    public Order placeOrder(Order order) {
        order.setStatus("PLACED");
        if (order.getRefundStatus() == null) {
            order.setRefundStatus("Refund Not initiated yet");
        }
        return orderRepository.save(order);
    }

    // Update order status
    public Order updateOrderStatus(Long orderId, String status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        order.setStatus(status);
        return orderRepository.save(order);
    }

    // Cancel order with default refund status
    public Order cancelOrder(Long orderId) {
        return cancelOrder(orderId, "Refund Not initiated yet");
    }

    // Cancel order with custom refund status
    public Order cancelOrder(Long orderId, String refundStatus) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        order.setStatus("CANCELLED");
        order.setRefundStatus(refundStatus);
        return orderRepository.save(order);
    }

    // Admin: mark refund as completed
    public Order initiateRefund(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        if (!"CANCELLED".equalsIgnoreCase(order.getStatus())) {
            throw new RuntimeException("Only cancelled orders can be refunded");
        }
        if ("Amount not Paid (COD)".equalsIgnoreCase(order.getRefundStatus())) {
            throw new RuntimeException("Cannot initiate refund: Amount not Paid (COD)");
        }
        order.setRefundStatus("Amount Refunded");
        return orderRepository.save(order);
    }

    // For user: get cancelled orders
    public List<Order> findCancelledOrdersByUserId(Long userId) {
        return orderRepository.findByUserIdAndStatus(userId, "CANCELLED");
    }

    // For admin: get all cancelled orders
    public List<Order> getCancelledOrders() {
        return orderRepository.findByStatus("CANCELLED");
    }

    // Assign delivery boy
    public Order assignDeliveryBoy(Long orderId, Long deliveryBoyId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        DeliveryBoy deliveryBoy = deliveryBoyRepository.findById(deliveryBoyId)
                .orElseThrow(() -> new RuntimeException("Delivery boy not found"));

        if (!Boolean.TRUE.equals(deliveryBoy.getAvailability())) {
            throw new RuntimeException("Delivery boy not available");
        }

        deliveryBoy.setAvailability(false);
        deliveryBoy.setAssignedOrder(order);
        deliveryBoyRepository.save(deliveryBoy);

        order.setAssignedDeliveryBoy(deliveryBoy);
        order.setStatus("ASSIGNED");
        return orderRepository.save(order);
    }

    public List<Order> getOrdersByStatuses(List<String> statuses) {
        return orderRepository.findByStatusIn(statuses);
    }

    public List<Order> getOrdersByStatus(String status) {
        return orderRepository.findByStatus(status);
    }

    public List<Order> getOrdersByUser(Long userId) {
        return orderRepository.findByUserId(userId);
    }

    public List<Order> getActiveOrdersByUser(Long userId) {
        return orderRepository.findByUserIdAndStatusNot(userId, "CANCELLED");
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public Order getOrderById(Long orderId) {
        return orderRepository.findById(orderId).orElse(null);
    }

    public List<Order> getOrdersForDeliveryAssignment() {
        List<String> eligibleStatuses = List.of("PAID", "PLACED", "PENDING_PAYMENT");
        return orderRepository.findByStatusIn(eligibleStatuses);
    }
}
