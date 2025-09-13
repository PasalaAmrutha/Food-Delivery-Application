package com.projectfood.service;

import com.projectfood.entity.Restaurant;
import com.projectfood.repository.RestaurantRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class RestaurantServiceImpl implements RestaurantService {

    private final RestaurantRepository repo;

    public RestaurantServiceImpl(RestaurantRepository repo) {
        this.repo = repo;
    }

    @Override
    public Restaurant save(Restaurant r) {
        if (repo.findByNameContainingIgnoreCase(r.getName()).stream().anyMatch(existing -> existing.getName().equalsIgnoreCase(r.getName()))) {
            throw new IllegalArgumentException("Restaurant with this name already exists");
        }
        return repo.save(r);
    }

    @Override
    public Optional<Restaurant> get(Long id) {
        return repo.findById(id);
    }

    @Override
    public List<Restaurant> listAll() {
        return repo.findAll();
    }

    @Override
    public List<Restaurant> search(String q) {
        if (q == null || q.isBlank()) return listAll();
        List<Restaurant> list = repo.findByNameContainingIgnoreCase(q);
        return list;
    }

    @Override
    public List<Restaurant> listByCity(String city, String q) {
        if (city == null || city.isBlank()) return search(q);
        if (q == null || q.isBlank()) return repo.findByCityIgnoreCase(city);
        return repo.findByCityIgnoreCaseAndNameContainingIgnoreCase(city, q);
    }

    @Override
    public Restaurant update(Long id, Restaurant r) {
        return repo.findById(id).map(existing -> {
            // check for duplicate name on update
            if (!existing.getName().equalsIgnoreCase(r.getName()) &&
                    repo.findByNameContainingIgnoreCase(r.getName()).stream()
                        .anyMatch(e -> e.getName().equalsIgnoreCase(r.getName()))) {
                throw new IllegalArgumentException("Restaurant with this name already exists");
            }

            existing.setName(r.getName());
            existing.setDescription(r.getDescription());
            existing.setImageUrl(r.getImageUrl());
            existing.setLocation(r.getLocation());
            existing.setCity(r.getCity());
            existing.setRating(r.getRating());
            return repo.save(existing);
        }).orElseThrow(() -> new IllegalArgumentException("Restaurant not found"));
    }

    @Override
    public void delete(Long id) {
        repo.deleteById(id);
    }
}
