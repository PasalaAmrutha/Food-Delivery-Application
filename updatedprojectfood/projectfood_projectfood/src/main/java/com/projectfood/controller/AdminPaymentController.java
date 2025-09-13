package com.projectfood.controller;

import com.projectfood.entity.Payment;
import com.projectfood.service.PaymentService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/payments")
public class AdminPaymentController {

    @Autowired
    private PaymentService paymentService;

    // List pending COD payments only
    @GetMapping
    public String listCodPayments(Model model) {
        List<Payment> codPayments = paymentService.getPendingCodPayments();
        model.addAttribute("codPayments", codPayments);
        return "payment-list"; // Your Thymeleaf template
    }

    // Confirm COD payment sets to SUCCESSFUL
    @PostMapping("/{paymentId}/confirm")
    public String confirmCodPayment(@PathVariable Long paymentId) {
        paymentService.confirmCodPaymentById(paymentId);
        return "redirect:/payments";
    }
}
