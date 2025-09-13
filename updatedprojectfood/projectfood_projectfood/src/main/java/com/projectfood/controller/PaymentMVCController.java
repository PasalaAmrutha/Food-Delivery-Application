package com.projectfood.controller;

import java.security.Principal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.ui.Model;

import com.projectfood.entity.Order;
import com.projectfood.entity.User;
import com.projectfood.service.OrderService;
import com.projectfood.service.PaymentService;
import com.projectfood.service.UserService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/payments")
public class PaymentMVCController {

    @Autowired
    private PaymentService paymentService;
    private UserService userService;
    @Autowired
    private OrderService orderService;
    @PostMapping("/process")
    public String processPayment(
        @RequestParam Long orderId,
        @RequestParam Double amount,
        @RequestParam String paymentMode,
        Model model) {

        paymentService.processPayment(orderId, amount, paymentMode, null);
        return "redirect:/orders/confirm/" + orderId;
    }
    
    @GetMapping("/payments/pay/{orderId}")
    public String showPaymentPage(@PathVariable Long orderId, HttpSession session, Model model) {
        Order order = orderService.getOrderById(orderId);
        User loggedUser = (User) session.getAttribute("loggedUser"); // from login

        model.addAttribute("order", order);
        model.addAttribute("user", loggedUser); // ✅ now user.city and user.location work

        return "payment_form"; 
    }

}
