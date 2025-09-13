package com.projectfood.controller;

import com.projectfood.entity.User;
import com.projectfood.service.RestaurantService;
import com.projectfood.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
public class UserController {

    private final UserService userService;
    private final RestaurantService restaurantService;

    public UserController(UserService userService, RestaurantService restaurantService) {
        this.userService = userService;
        this.restaurantService = restaurantService;
    }

    @GetMapping("/signup")
    public String signupForm(Model model) {
        model.addAttribute("user", new User());
        return "signup";
    }

    @PostMapping("/signup")
    public String signup(@Valid @ModelAttribute("user") User user, BindingResult result, Model model) {
        if (result.hasErrors()) return "signup";
        try {
            userService.register(user);
            model.addAttribute("message", "Signup successful. Please login.");
            return "redirect:/login";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "signup";
        }
    }

    @GetMapping("/login")
    public String loginForm(Model model) {
        model.addAttribute("user", new User());
        return "login";
    }

    @PostMapping("/login")
    public String login(@ModelAttribute("user") User u, HttpSession session, Model model) {
        try {
            User logged = userService.login(u.getName(), u.getPassword());
            session.setAttribute("loggedUser", logged);
            return "redirect:/user-home";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "login";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    // User home page with city input
    @GetMapping("/user-home")
    public String userHome() {
        return "index"; // show homepage
    }

    // City search and restaurant filtering
    @GetMapping("/user/city")
    public String listByCity(@RequestParam("city") String city,
                             @RequestParam(value="q", required=false) String q,
                             Model model, HttpSession session) {
        User u = (User) session.getAttribute("loggedUser");
        if (u == null) return "redirect:/login";

        session.setAttribute("selectedCity", city); // save city in session
        model.addAttribute("restaurants", restaurantService.listByCity(city, q));
        model.addAttribute("city", city);
        model.addAttribute("q", q==null?"":q);

        // ✅ add availability map
        model.addAttribute("availableMap", RestaurantController.getAvailabilityMap());

        return "city-restaurants";
    }
 // --- NEW: Profile page (requires login)
    @GetMapping("/profile")
    public String profile(HttpSession session, Model model) {
        User u = (User) session.getAttribute("loggedUser");
        if (u == null) return "redirect:/login";
        // If you prefer to re-fetch from DB: userService.findById(u.getId())...
        model.addAttribute("user", u);
        return "profile";
    }

    // --- NEW: Orders page (placeholder content)
    @GetMapping("/user/orders")
    public String orders(HttpSession session) {
        User u = (User) session.getAttribute("loggedUser");
        if (u == null) return "redirect:/login";
        return "orders";
    }

}
