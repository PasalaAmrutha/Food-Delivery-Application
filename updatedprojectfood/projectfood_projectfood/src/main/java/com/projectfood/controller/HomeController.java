package com.projectfood.controller;

import com.projectfood.service.RestaurantService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final RestaurantService service;

    public HomeController(RestaurantService service) {
        this.service = service;
    }

    @GetMapping("/")
    public String home(Model model, HttpSession session) {
        model.addAttribute("loggedUser", session.getAttribute("loggedUser"));
        model.addAttribute("restaurants", service.listAll());  // Added use of service
        model.addAttribute("pageTitle", "FoodDelivery");
        return "index";
    }

}
