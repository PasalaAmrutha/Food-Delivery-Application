package com.projectfood.service;

import com.projectfood.entity.Order;
import com.projectfood.entity.Payment;
import com.projectfood.repository.OrderRepository;
import com.projectfood.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
public class PaymentService {
	
	

    @Autowired
    private PaymentRepository paymentRepo;

    @Autowired
    private OrderRepository orderRepo;

    

    public Payment processPayment(Long orderId, Double amount, String mode, String transactionId) {
        Order order = orderRepo.findById(orderId)
            .orElseThrow(() -> new RuntimeException("Order not found"));

        Payment payment = new Payment();
        payment.setOrderId(orderId);
        payment.setAmount(amount);
        payment.setpaymentMode(mode);
        if ("ONLINE".equalsIgnoreCase(mode)) {
            // Generate random transaction ID automatically
            payment.setTransactionId(UUID.randomUUID().toString());
        } else {
            payment.setTransactionId(null); // No txn ID for COD
        }
        payment.setCreatedAt(new Date());

        if ("COD".equalsIgnoreCase(mode)) {
            payment.setStatus("PENDING");
            order.setStatus("PENDING_PAYMENT");
        } else {
            payment.setStatus("SUCCESSFUL");
            order.setStatus("PAID");
        }

        paymentRepo.save(payment);
        orderRepo.save(order);

        return payment;
    }


    public Payment confirmCodPayment(Long orderId) {
        List<Payment> payments = paymentRepo.findByOrderId(orderId);
        // Filter to find the right payment - e.g., PENDING and COD mode
        Payment codPayment = payments.stream()
            .filter(p -> "COD".equalsIgnoreCase(p.getpaymentMode()) && "PENDING".equalsIgnoreCase(p.getStatus()))
            .findFirst()
            .orElseThrow(() -> new RuntimeException("No pending COD payment found for this order"));

        codPayment.setStatus("SUCCESSFUL");
        paymentRepo.save(codPayment);

        Order order = orderRepo.findById(orderId)
            .orElseThrow(() -> new RuntimeException("Order not found"));
        order.setStatus("PAID");
        orderRepo.save(order);

        return codPayment;
    }
 // Add below other existing methods

 // Example - your method to get only pending COD payments
    public List<Payment> getPendingCodPayments() {
        return paymentRepo.findByStatusAndPaymentMode("PENDING", "COD");
    }


    public void confirmCodPaymentById(Long paymentId) {
        Payment payment = paymentRepo.findById(paymentId)
            .orElseThrow(() -> new RuntimeException("Payment not found"));
        if (!"COD".equalsIgnoreCase(payment.getpaymentMode()) || !"PENDING".equalsIgnoreCase(payment.getStatus())) {
            throw new RuntimeException("Invalid payment status or mode");
        }
        payment.setStatus("SUCCESSFUL");
        paymentRepo.save(payment);

        // Also update order status
        Order order = orderRepo.findById(payment.getOrderId())
            .orElseThrow(() -> new RuntimeException("Order not found"));
        order.setStatus("PAID");
        orderRepo.save(order);
    }

    public Payment getPaymentByOrderId(Long orderId) {
        return paymentRepo.findTopByOrderIdOrderByCreatedAtDesc(orderId).orElse(null);
    }



}
