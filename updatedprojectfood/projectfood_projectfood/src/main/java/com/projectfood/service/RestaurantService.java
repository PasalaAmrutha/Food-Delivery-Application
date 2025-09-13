package com.projectfood.service;



import com.projectfood.entity.Restaurant;
import java.util.List;
import java.util.Optional;

public interface RestaurantService {
    Restaurant save(Restaurant r);
    Optional<Restaurant> get(Long id);
    List<Restaurant> listAll();
    List<Restaurant> search(String q);
    List<Restaurant> listByCity(String city, String q);
    Restaurant update(Long id, Restaurant r);
    void delete(Long id);
}