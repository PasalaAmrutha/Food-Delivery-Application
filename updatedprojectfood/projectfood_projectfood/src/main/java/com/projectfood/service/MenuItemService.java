package com.projectfood.service;

import com.projectfood.entity.MenuItem;
import com.projectfood.entity.Restaurant;

import java.util.List;
import java.util.Optional;

public interface MenuItemService {
    MenuItem save(MenuItem item);
    List<MenuItem> listAll();
    List<MenuItem> listByRestaurant(Restaurant restaurant);
    List<MenuItem> search(String q);
    Optional<MenuItem> get(Long id);
    MenuItem update(Long id, MenuItem item);
    void delete(Long id);

    boolean existsByNameForRestaurant(String name, Long restaurantId);
    boolean existsByNameForRestaurantExcludingId(String name, Long restaurantId, Long excludeId);
}
