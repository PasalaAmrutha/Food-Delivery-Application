package com.projectfood.service;

import com.projectfood.entity.MenuItem;
import com.projectfood.entity.Restaurant;
import com.projectfood.repository.MenuItemRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class MenuItemServiceImpl implements MenuItemService {

    private final MenuItemRepository repo;

    public MenuItemServiceImpl(MenuItemRepository repo) {
        this.repo = repo;
    }

    @Override
    public MenuItem save(MenuItem item) { return repo.save(item); }

    @Override
    public List<MenuItem> listAll() { return repo.findAll(); }

    @Override
    public List<MenuItem> listByRestaurant(Restaurant restaurant) {
        return repo.findByRestaurant(restaurant);
    }

    @Override
    public List<MenuItem> search(String q) {
        if (q == null || q.isBlank()) return listAll();
        return repo.findByNameContainingIgnoreCase(q);
    }

    @Override
    public Optional<MenuItem> get(Long id) { return repo.findById(id); }

    @Override
    public MenuItem update(Long id, MenuItem item) {
        return repo.findById(id).map(existing -> {
            existing.setName(item.getName());
            existing.setDescription(item.getDescription());
            existing.setPrice(item.getPrice());
            existing.setRating(item.getRating());
            existing.setImageUrl(item.getImageUrl());
            existing.setRestaurant(item.getRestaurant());
            return repo.save(existing);
        }).orElseThrow(() -> new IllegalArgumentException("Menu item not found"));
    }

    @Override
    public void delete(Long id) { repo.deleteById(id); }

    @Override
    public boolean existsByNameForRestaurant(String name, Long restaurantId) {
        return repo.existsByNameIgnoreCaseAndRestaurant_Id(name, restaurantId);
    }

    @Override
    public boolean existsByNameForRestaurantExcludingId(String name, Long restaurantId, Long excludeId) {
        return repo.existsByNameIgnoreCaseAndRestaurant_IdAndIdNot(name, restaurantId, excludeId);
    }
}
