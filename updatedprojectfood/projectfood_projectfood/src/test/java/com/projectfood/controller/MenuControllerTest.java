package com.projectfood.controller;

import com.projectfood.entity.MenuItem;
import com.projectfood.entity.Restaurant;
import com.projectfood.service.MenuItemService;
import com.projectfood.service.RestaurantService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class MenuControllerTest {

    @Mock
    private MenuItemService menuService;

    @Mock
    private RestaurantService restaurantService;

    @Mock
    private Model model;

    @Mock
    private BindingResult bindingResult;

    @InjectMocks
    private MenuController controller;

    private Restaurant restaurant;
    private MenuItem item;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        restaurant = new Restaurant();
        restaurant.setId(1L);
        restaurant.setName("Test Restaurant");

        item = new MenuItem();
        item.setId(10L);
        item.setName("Pizza");
        item.setDescription("Cheese Pizza");
        item.setPrice(200.0);
        item.setRestaurant(restaurant);
    }

    // ---------- ADMIN TESTS ----------

    @Test
    void createMenu_success() {
        when(bindingResult.hasErrors()).thenReturn(false);
        when(menuService.existsByNameForRestaurant(item.getName(), 1L)).thenReturn(false);
        when(restaurantService.get(1L)).thenReturn(Optional.of(restaurant));

        String view = controller.createMenu(item, bindingResult, model);

        verify(menuService).save(item);
        assertEquals("redirect:/menu/list", view);
    }

    @Test
    void listAllMenus_withResults() {
        when(menuService.search("Pizza")).thenReturn(List.of(item));

        String view = controller.listAllMenus("Pizza", model);

        verify(model).addAttribute("menus", List.of(item));
        assertEquals("view-menus", view);
    }

    @Test
    void listAllMenus_noResults() {
        when(menuService.search("Burger")).thenReturn(List.of());

        String view = controller.listAllMenus("Burger", model);

        verify(model).addAttribute("error", "No items found for \"Burger\"");
        assertEquals("view-menus", view);
    }

    @Test
    void updateMenu_success() {
        when(bindingResult.hasErrors()).thenReturn(false);
        when(menuService.existsByNameForRestaurantExcludingId(item.getName(), 1L, 10L)).thenReturn(false);
        when(restaurantService.get(1L)).thenReturn(Optional.of(restaurant));

        String view = controller.updateMenu(10L, item, bindingResult, model);

        verify(menuService).update(10L, item);
        assertEquals("redirect:/menu/list", view);
    }

    @Test
    void deleteMenu_success() {
        String view = controller.deleteMenu(10L);

        verify(menuService).delete(10L);
        assertEquals("redirect:/menu/list", view);
    }

    // ---------- USER TESTS ----------

    @Test
    void viewMenu_withResults() {
        when(restaurantService.get(1L)).thenReturn(Optional.of(restaurant));
        when(menuService.listByRestaurant(restaurant)).thenReturn(List.of(item));

        String view = controller.viewMenu(1L, "Pizza", model);

        verify(model).addAttribute("menus", List.of(item));
        assertEquals("restaurant-menu", view);
    }

    @Test
    void viewMenu_noResults() {
        when(restaurantService.get(1L)).thenReturn(Optional.of(restaurant));
        when(menuService.listByRestaurant(restaurant)).thenReturn(List.of());

        String view = controller.viewMenu(1L, "Burger", model);

        verify(model).addAttribute("menus", List.of());
        assertEquals("restaurant-menu", view);
    }
}
