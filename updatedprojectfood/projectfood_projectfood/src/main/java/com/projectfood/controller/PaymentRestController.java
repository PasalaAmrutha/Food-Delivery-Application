package com.projectfood.controller;

import com.projectfood.entity.Payment;
import com.projectfood.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentRestController {

    @Autowired
    private PaymentService paymentService;

    // Process payment (online or COD)
    @PostMapping("/process")
    public Payment processPayment(@RequestParam Long orderId,
                                  @RequestParam Double amount,
                                  @RequestParam String paymentMode,
                                  @RequestParam(required = false) String transactionId) {
        return paymentService.processPayment(orderId, amount, paymentMode, transactionId);
    }

    // Admin confirms COD payment
    @PutMapping("/confirm-cod/{orderId}")
    public Payment confirmCodPayment(@PathVariable Long orderId) {
        return paymentService.confirmCodPayment(orderId);
    }
    
    
}
