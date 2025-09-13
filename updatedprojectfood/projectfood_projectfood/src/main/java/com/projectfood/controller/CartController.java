package com.projectfood.controller;

import com.projectfood.entity.CartItem;
import com.projectfood.entity.MenuItem;
import com.projectfood.entity.Order;
import com.projectfood.entity.User;
import com.projectfood.service.CartService;
import com.projectfood.service.MenuItemService;
import com.projectfood.service.OrderService;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/cart")
public class CartController {

    private final MenuItemService menuService;
    private final CartService cartService;
    @Autowired
    private OrderService orderService;

    public CartController(MenuItemService menuService, CartService cartService) {
        this.menuService = menuService;
        this.cartService = cartService;
    }

    private User requireUser(HttpSession session) {
        User u = (User) session.getAttribute("loggedUser");
        if (u == null) throw new IllegalStateException("Please login to access cart");
        return u;
    }

    @GetMapping
    public String viewCart(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedUser");
        if (user == null) {
            model.addAttribute("error", "Please login to view your cart.");
            model.addAttribute("cartItems", List.of());
            model.addAttribute("total", 0.0);
            model.addAttribute("count", 0);
            return "cart";
        }

        List<CartItem> items = cartService.listByUser(user);
        double total = items.stream().mapToDouble(ci -> ci.getPrice() * ci.getQuantity()).sum();
        int count = items.stream().mapToInt(CartItem::getQuantity).sum();

        model.addAttribute("cartItems", items);
        model.addAttribute("total", total);
        model.addAttribute("count", count);
        return "cart";
    }

    @PostMapping("/add/{id}")
    public String addToCart(@PathVariable Long id, HttpSession session, Model model) {
        User user = requireUser(session);
        MenuItem item = menuService.get(id).orElse(null);
        if (item == null) {
            model.addAttribute("message", "Menu item not found");
            return "redirect:/cart";
        }
        cartService.addOrIncrement(user, item);
        return "redirect:/cart";
    }

    @PostMapping("/remove/{id}")
    public String removeFromCart(@PathVariable Long id, HttpSession session) {
        User user = requireUser(session);
        MenuItem item = menuService.get(id).orElse(null);
        if (item != null) cartService.remove(user, item);
        return "redirect:/cart";
    }

    @PostMapping("/update/{id}")
    public String updateQuantity(@PathVariable Long id, @RequestParam int quantity, HttpSession session) {
        User user = requireUser(session);
        MenuItem item = menuService.get(id).orElse(null);
        if (item != null && quantity > 0) {
            cartService.updateQuantity(user, item, quantity);
        }
        return "redirect:/cart";
    }

    @PostMapping("/clear")
    public String clearCart(HttpSession session) {
        User user = requireUser(session);
        cartService.clear(user);
        return "redirect:/cart";
    }

    @PostMapping("/order")
    public String placeOrder(HttpSession session, Model model) {
        User user = requireUser(session);

        List<CartItem> cartItems = cartService.listByUser(user);
        if (cartItems == null || cartItems.isEmpty()) {
            model.addAttribute("message", "Your cart is empty!");
            return "order-success"; // or redirect to cart page
        }

        // Compose "items" string for Order from cart items
        String itemsDescription = cartItems.stream()
            .map(ci -> ci.getQuantity() + " x " + ci.getItemName())
            .collect(Collectors.joining(", "));

        // Calculate total price
        double totalPrice = cartItems.stream()
            .mapToDouble(ci -> ci.getPrice() * ci.getQuantity())
            .sum();

        // Create the Order entity
        Order order = new Order();
        order.setUserId(user.getId());
        // Optional: Set restaurantId if all items belong to one restaurant
        if (!cartItems.isEmpty()) {
            order.setRestaurantId(cartItems.get(0).getRestaurant().getId());
        }
        order.setItems(itemsDescription);
        order.setTotalPrice(totalPrice);
        order.setStatus("PLACED");  // Initial status
        order.setCreatedAt(new Date());

        // Save order using OrderService
        Order savedOrder = orderService.placeOrder(order);

        // Clear user's cart
        cartService.clear(user);

        // Redirect to payment page for this order
        return "redirect:/payments/pay/" + savedOrder.getId();
    }


}
