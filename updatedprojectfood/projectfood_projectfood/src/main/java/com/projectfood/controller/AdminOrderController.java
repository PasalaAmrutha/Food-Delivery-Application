package com.projectfood.controller;

import com.projectfood.entity.Order;
import com.projectfood.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin/orders")
public class AdminOrderController {

    @Autowired
    private OrderService orderService;

    @GetMapping("/cancelled")
    public String showCancelledOrders(Model model) {
        List<Order> cancelledOrders = orderService.getCancelledOrders();
        model.addAttribute("cancelledOrders", cancelledOrders);
        return "admin_cancelled_orders";
    }

    @PostMapping("/{orderId}/refund")
    @ResponseBody
    public ResponseEntity<String> initiateRefund(@PathVariable Long orderId) {
        Order order = orderService.getOrderById(orderId);
        if (order == null || !"CANCELLED".equalsIgnoreCase(order.getStatus())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Invalid order or order not cancelled");
        }
        if ("Amount not Paid (COD)".equalsIgnoreCase(order.getRefundStatus())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Cannot initiate refund: Amount not Paid (COD)");
        }
        orderService.initiateRefund(orderId);
        return ResponseEntity.ok("Refund initiated for order #" + orderId);
    }
}
