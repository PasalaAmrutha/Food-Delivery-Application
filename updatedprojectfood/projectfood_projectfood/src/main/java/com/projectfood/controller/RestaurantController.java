package com.projectfood.controller;

import com.projectfood.entity.Restaurant;
import com.projectfood.service.RestaurantService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;
import java.util.List;

@Controller
public class RestaurantController {

    private final RestaurantService service;

    // In-memory availability map (restaurantId -> available)
    private static final Map<Long, Boolean> availabilityMap = new ConcurrentHashMap<>();

    public RestaurantController(RestaurantService service) {
        this.service = service;
    }

    // ✅ expose availability map for other controllers
    public static Map<Long, Boolean> getAvailabilityMap() {
        return availabilityMap;
    }

    @GetMapping("/addrestaurant")
    public String addLanding() {
        return "add-restaurant";
    }

    @GetMapping("/restaurants/new")
    public String newForm(Model model) {
        model.addAttribute("restaurant", new Restaurant());
        model.addAttribute("formTitle", "Add New Restaurant");
        return "restaurant-form";
    }

    @PostMapping("/restaurants")
    public String create(@Valid @ModelAttribute("restaurant") Restaurant r,
                         BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("formTitle", "Add New Restaurant");
            return "restaurant-form";
        }
        try {
            service.save(r);
            return "redirect:/restaurants/list";
        } catch (IllegalArgumentException e) {
            model.addAttribute("formTitle", "Add New Restaurant");
            model.addAttribute("error", e.getMessage());
            return "restaurant-form";
        }
    }

    @PostMapping("/restaurants/{id}/delete")
    public String delete(@PathVariable Long id) {
        service.delete(id);
        availabilityMap.remove(id); // remove when restaurant deleted
        return "redirect:/restaurants/list";
    }

    @GetMapping("/restaurants/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        Restaurant r = service.get(id).orElseThrow(() -> new IllegalArgumentException("Restaurant not found"));
        model.addAttribute("restaurant", r);
        model.addAttribute("formTitle", "Update Restaurant");
        return "restaurant-form";
    }

    @PostMapping("/restaurants/{id}/update")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("restaurant") Restaurant r,
                         BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("formTitle", "Update Restaurant");
            return "restaurant-form";
        }
        try {
            service.update(id, r);
            return "redirect:/restaurants/list";
        } catch (IllegalArgumentException e) {
            model.addAttribute("restaurant", r);
            model.addAttribute("formTitle", "Update Restaurant");
            model.addAttribute("error", e.getMessage());
            return "restaurant-form";
        }
    }

    // Admin list page: shows availability dropdown per restaurant
    @GetMapping("/restaurants/list")
    public String listAll(@RequestParam(value = "q", required = false) String q, Model model) {
        List<Restaurant> list = service.search(q);
        model.addAttribute("restaurants", list);
        model.addAttribute("q", q == null ? "" : q);

        // Ensure availabilityMap has entry for each restaurant (default true)
        list.forEach(r -> {
            if (r.getId() != null) availabilityMap.putIfAbsent(r.getId(), true);
        });

        model.addAttribute("availableMap", availabilityMap);

        if (list.isEmpty()) {
            model.addAttribute("error", "No restaurants found");
        }
        return "view-restaurants";
    }

    // Endpoint to update availability from admin dropdown
    @PostMapping("/restaurants/{id}/availability")
    public String updateAvailability(@PathVariable Long id, @RequestParam("available") boolean available) {
        availabilityMap.put(id, available);
        return "redirect:/restaurants/list";
    }

    // User city listing
    @GetMapping("/city")
    public String listByCity(@RequestParam("city") String city,
                             @RequestParam(value = "q", required = false) String q,
                             Model model) {
        List<Restaurant> list = service.listByCity(city, q);

        // Ensure availability entries exist (default true)
        list.forEach(r -> {
            if (r.getId() != null) availabilityMap.putIfAbsent(r.getId(), true);
        });

        model.addAttribute("restaurants", list);
        model.addAttribute("city", city);
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("availableMap", availabilityMap);

        if (list.isEmpty()) {
            model.addAttribute("error", "No restaurants found in this city");
        }
        return "city-restaurants";
    }
}
