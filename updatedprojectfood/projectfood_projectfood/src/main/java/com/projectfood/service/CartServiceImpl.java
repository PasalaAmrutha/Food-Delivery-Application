package com.projectfood.service;

import com.projectfood.entity.CartItem;
import com.projectfood.entity.MenuItem;
import com.projectfood.entity.User;
import com.projectfood.repository.CartRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CartServiceImpl implements CartService {

    private final CartRepository repo;

    public CartServiceImpl(CartRepository repo) {
        this.repo = repo;
    }

    @Override
    public List<CartItem> listByUser(User user) {
        return repo.findByUser(user);
    }

    @Override
    @Transactional
    public void addOrIncrement(User user, MenuItem item) {
        repo.findByUserAndMenuItem(user, item).ifPresentOrElse(ci -> {
            ci.setQuantity(ci.getQuantity() + 1);
            repo.save(ci);
        }, () -> {
            CartItem ci = new CartItem();
            ci.setUser(user);
            ci.setMenuItem(item);
            ci.setRestaurant(item.getRestaurant());
            ci.setRestaurantName(item.getRestaurant().getName());
            ci.setItemName(item.getName());
            ci.setPrice(item.getPrice());
            ci.setQuantity(1);
            repo.save(ci);
        });
    }

    @Override
    @Transactional
    public void updateQuantity(User user, MenuItem item, int quantity) {
        repo.findByUserAndMenuItem(user, item).ifPresent(ci -> {
            ci.setQuantity(quantity);
            repo.save(ci);
        });
    }

    @Override
    @Transactional
    public void remove(User user, MenuItem item) {
        repo.findByUserAndMenuItem(user, item).ifPresent(repo::delete);
    }

    @Override
    @Transactional
    public void clear(User user) {
        repo.deleteByUser(user);
    }
}
