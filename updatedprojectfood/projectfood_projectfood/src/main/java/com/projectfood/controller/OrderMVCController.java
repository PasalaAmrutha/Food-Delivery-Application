package com.projectfood.controller;

import com.projectfood.entity.Order;
import com.projectfood.entity.Payment;
import com.projectfood.entity.User;
import com.projectfood.service.OrderService;
import com.projectfood.service.PaymentService;
import jakarta.servlet.http.HttpSession;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class OrderMVCController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private PaymentService paymentService;

    @GetMapping("/orders/confirm/{orderId}")
    public String showOrderConfirmation(@PathVariable Long orderId, Model model) {
        Order order = orderService.getOrderById(orderId);
        Payment payment = paymentService.getPaymentByOrderId(orderId);
        model.addAttribute("order", order);
        model.addAttribute("payment", payment);
        model.addAttribute("deliveryBoy", order != null ? order.getAssignedDeliveryBoy() : null);
        return "order_confirm";
    }

    @GetMapping("/orders/new")
    public String showPlaceOrderForm(Model model) {
        model.addAttribute("order", new Order());
        return "order_form";
    }

    @GetMapping("/orders")
    public String showOrdersList(Model model, HttpSession session) {
        User loggedUser = (User) session.getAttribute("loggedUser");
        if (loggedUser == null) {
            return "redirect:/login";
        }
        List<Order> orders = orderService.getActiveOrdersByUser(loggedUser.getId());
        model.addAttribute("orders", orders);
        return "order_list";
    }

    @PostMapping("/orders/cancel/{orderId}")
    public String cancelOrder(@PathVariable Long orderId, HttpSession session, Model model) {
        User loggedUser = (User) session.getAttribute("loggedUser");
        if (loggedUser == null) {
            return "redirect:/login";
        }
        Order order = orderService.getOrderById(orderId);
        if (order == null || !order.getUserId().equals(loggedUser.getId())) {
            model.addAttribute("error", "Invalid order cancellation attempt");
            return "error";
        }

        // Differentiate refund status based on order state
        if ("PENDING_PAYMENT".equalsIgnoreCase(order.getStatus())) {
            orderService.cancelOrder(orderId, "Amount not Paid (COD)");
        } else {
            orderService.cancelOrder(orderId, "Refund Not initiated yet");
        }

        model.addAttribute("message", "Your order is cancelled.");
        return "redirect:/orders/cancelled";
    }

    @GetMapping("/orders/cancelled")
    public String viewUserCancelledOrders(Model model, HttpSession session) {
        User loggedUser = (User) session.getAttribute("loggedUser");
        if (loggedUser == null) {
            return "redirect:/login";
        }
        List<Order> cancelledOrders = orderService.findCancelledOrdersByUserId(loggedUser.getId());
        model.addAttribute("cancelledOrders", cancelledOrders);
        return "cancelled_orders";
    }

    @PostMapping("/orders/save")
    public String saveOrder(@ModelAttribute Order order) {
        Order savedOrder = orderService.placeOrder(order);
        return "redirect:/payments/pay/" + savedOrder.getId();
    }

    @GetMapping("/payments/pay/{orderId}")
    public String showPaymentPage(@PathVariable Long orderId, Model model) {
        Order order = orderService.getOrderById(orderId);
        model.addAttribute("order", order);
        return "payment_form";
    }
}
