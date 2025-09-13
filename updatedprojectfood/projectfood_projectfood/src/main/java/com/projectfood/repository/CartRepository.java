package com.projectfood.repository;

import com.projectfood.entity.CartItem;
import com.projectfood.entity.MenuItem;
import com.projectfood.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CartRepository extends JpaRepository<CartItem, Long> {
    List<CartItem> findByUser(User user);
    Optional<CartItem> findByUserAndMenuItem(User user, MenuItem menuItem);
    void deleteByUser(User user);
    boolean existsByUserAndMenuItem(User user, MenuItem menuItem);
}
