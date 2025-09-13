package com.projectfood.repository;

import com.projectfood.entity.MenuItem;
import com.projectfood.entity.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {
    List<MenuItem> findByRestaurant(Restaurant restaurant);
    List<MenuItem> findByNameContainingIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndRestaurant_Id(String name, Long restaurantId);

    boolean existsByNameIgnoreCaseAndRestaurant_IdAndIdNot(String name, Long restaurantId, Long excludeId);
}
