package com.projectfood.controller;

import com.projectfood.entity.DeliveryBoy;
import com.projectfood.entity.Order;
import com.projectfood.service.DeliveryBoyService;
import com.projectfood.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/delivery-boys")
public class AdminDeliveryBoyController {

    @Autowired
    private DeliveryBoyService deliveryBoyService;

    @Autowired
    private OrderService orderService;

    // Show add delivery boy form
    @GetMapping("/new")
    public String showAddDeliveryBoyForm(Model model) {
        model.addAttribute("deliveryBoy", new DeliveryBoy());
        return "delivery-boy-form";
    }

    // Handle delivery boy add POST
    @PostMapping("/new")
    public String addDeliveryBoy(@ModelAttribute DeliveryBoy deliveryBoy) {
        deliveryBoy.setAvailability(true);
        deliveryBoyService.save(deliveryBoy);
        return "redirect:/delivery-boys/list";
    }

    // List all delivery boys
    @GetMapping("/list")
    public String listDeliveryBoys(Model model) {
        model.addAttribute("deliveryBoys", deliveryBoyService.findAll());
        return "delivery-boy-list";
    }

    // Show assign delivery boy page with all eligible orders (COD confirmed + online paid)
    @GetMapping("/assign")
    public String showAssignPage(Model model) {
        List<Order> orders = orderService.getOrdersForDeliveryAssignment();
        List<DeliveryBoy> available = deliveryBoyService.findAvailable();
        model.addAttribute("orders", orders);
        model.addAttribute("deliveryBoys", available);
        return "assign-delivery-boy";
    }


    // Assign a delivery boy to order
    @PostMapping("/assign")
    public String assignDeliveryBoy(@RequestParam Long orderId, @RequestParam Long deliveryBoyId) {
        orderService.assignDeliveryBoy(orderId, deliveryBoyId);
        return "redirect:/delivery-boys/assign";
    }
}
