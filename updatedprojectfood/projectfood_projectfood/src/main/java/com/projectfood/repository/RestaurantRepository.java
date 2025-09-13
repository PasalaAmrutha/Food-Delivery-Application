package com.projectfood.repository;



import com.projectfood.entity.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
    List<Restaurant> findByCityIgnoreCase(String city);
    List<Restaurant> findByNameContainingIgnoreCase(String name);
    List<Restaurant> findByCityIgnoreCaseAndNameContainingIgnoreCase(String city, String name);
}