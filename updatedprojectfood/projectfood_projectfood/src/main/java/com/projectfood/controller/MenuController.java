package com.projectfood.controller;

import com.projectfood.entity.MenuItem;
import com.projectfood.entity.Restaurant;
import com.projectfood.service.MenuItemService;
import com.projectfood.service.RestaurantService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import org.springframework.validation.BindingResult;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Controller
public class MenuController {

    private final MenuItemService menuService;
    private final RestaurantService restaurantService;

    // ✅ Availability map for menu items
    private static final Map<Long, Boolean> menuAvailabilityMap = new ConcurrentHashMap<>();

    public MenuController(MenuItemService menuService, RestaurantService restaurantService) {
        this.menuService = menuService;
        this.restaurantService = restaurantService;
    }
    @GetMapping("/menu/new")
    public String newMenuForm(Model model) {
        model.addAttribute("menuItem", new MenuItem());
        model.addAttribute("restaurants", restaurantService.listAll());
        model.addAttribute("formTitle", "Add Menu Item");
        return "menu-form";
    }

    @PostMapping("/menu")
    public String createMenu(@Valid @ModelAttribute("menuItem") MenuItem item,
                             BindingResult result, Model model) {
        if (item.getRestaurant() == null || item.getRestaurant().getId() == null) {
            result.rejectValue("restaurant", "restaurant", "Please select a restaurant");
        }

        if (!result.hasErrors()) {
            Long restaurantId = item.getRestaurant().getId();
            // Duplicate check per restaurant
            if (menuService.existsByNameForRestaurant(item.getName(), restaurantId)) {
                model.addAttribute("error", "Menu item already present in this restaurant");
                model.addAttribute("restaurants", restaurantService.listAll());
                model.addAttribute("formTitle", "Add Menu Item");
                return "menu-form";
            }
        }

        if (result.hasErrors()) {
            model.addAttribute("restaurants", restaurantService.listAll());
            model.addAttribute("formTitle", "Add Menu Item");
            return "menu-form";
        }

        Long restaurantId = item.getRestaurant().getId();
        item.setRestaurant(
                restaurantService.get(restaurantId)
                        .orElseThrow(() -> new IllegalArgumentException("Restaurant not found"))
        );

        menuService.save(item);
        return "redirect:/menu/list";
    }

    @GetMapping("/menu/{id}/edit")
    public String editMenu(@PathVariable Long id, Model model) {
        MenuItem item = menuService.get(id).orElseThrow(() -> new IllegalArgumentException("Menu not found"));
        model.addAttribute("menuItem", item);
        model.addAttribute("restaurants", restaurantService.listAll());
        model.addAttribute("formTitle", "Update Menu Item");
        return "menu-form";
    }

    // ✅ expose availability map (like restaurant controller)
    public static Map<Long, Boolean> getMenuAvailabilityMap() {
        return menuAvailabilityMap;
    }
    @PostMapping("/menu/{id}/update")
    public String updateMenu(@PathVariable Long id,
                             @Valid @ModelAttribute("menuItem") MenuItem item,
                             BindingResult result, Model model) {
        if (item.getRestaurant() == null || item.getRestaurant().getId() == null) {
            result.rejectValue("restaurant", "restaurant", "Please select a restaurant");
        }

        if (!result.hasErrors()) {
            Long restaurantId = item.getRestaurant().getId();
            // If name changed or restaurant changed, check duplicate excluding current record
            boolean duplicate = menuService.existsByNameForRestaurantExcludingId(item.getName(), restaurantId, id);
            if (duplicate) {
                model.addAttribute("error", "Menu item already present in this restaurant");
                model.addAttribute("restaurants", restaurantService.listAll());
                model.addAttribute("formTitle", "Update Menu Item");
                return "menu-form";
            }
        }

        if (result.hasErrors()) {
            model.addAttribute("restaurants", restaurantService.listAll());
            model.addAttribute("formTitle", "Update Menu Item");
            return "menu-form";
        }

        Long restaurantId = item.getRestaurant().getId();
        item.setRestaurant(
                restaurantService.get(restaurantId)
                        .orElseThrow(() -> new IllegalArgumentException("Restaurant not found"))
        );

        menuService.update(id, item);
        return "redirect:/menu/list";
    }

    @PostMapping("/menu/{id}/delete")
    public String deleteMenu(@PathVariable Long id) {
        menuService.delete(id);
        return "redirect:/menu/list";
    }


    @GetMapping("/menu/list")
    public String listAllMenus(@RequestParam(value = "q", required = false) String q, Model model) {
        List<MenuItem> list = menuService.search(q);

        // initialize with default "true"
        list.forEach(m -> {
            if (m.getId() != null) menuAvailabilityMap.putIfAbsent(m.getId(), true);
        });

        model.addAttribute("menus", list);
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("availableMap", menuAvailabilityMap);

        if (list.isEmpty()) {
            model.addAttribute("error", (q == null || q.isBlank()) ? "No menu items found." : "No items found for \"" + q + "\"");
        }
        return "view-menus";
    }

    // ✅ toggle availability
    @PostMapping("/menu/{id}/availability")
    public String updateAvailability(@PathVariable Long id, @RequestParam boolean available) {
        menuAvailabilityMap.put(id, available);
        return "redirect:/menu/list";
    }

    @GetMapping("/restaurants/{id}/menu")
    public String viewMenu(@PathVariable Long id,
                           @RequestParam(value = "q", required = false) String q,
                           Model model) {
        Restaurant r = restaurantService.get(id)
                .orElseThrow(() -> new IllegalArgumentException("Restaurant not found"));

        List<MenuItem> items = menuService.listByRestaurant(r);

        // Ensure availability entries exist
        items.forEach(m -> {
            if (m.getId() != null) menuAvailabilityMap.putIfAbsent(m.getId(), true);
        });

        if (q != null && !q.isBlank()) {
            String term = q.trim().toLowerCase();
            items = items.stream()
                    .filter(m -> m.getName() != null && m.getName().toLowerCase().contains(term))
                    .toList();
            model.addAttribute("q", q);
        } else {
            model.addAttribute("q", "");
        }

        model.addAttribute("restaurant", r);
        model.addAttribute("menus", items);
        model.addAttribute("availableMap", menuAvailabilityMap);
        return "restaurant-menu";
    }
}
