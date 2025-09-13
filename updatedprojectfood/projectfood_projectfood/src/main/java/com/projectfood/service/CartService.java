package com.projectfood.service;

import com.projectfood.entity.CartItem;
import com.projectfood.entity.MenuItem;
import com.projectfood.entity.User;

import java.util.List;

public interface CartService {
    List<CartItem> listByUser(User user);
    void addOrIncrement(User user, MenuItem item);
    void updateQuantity(User user, MenuItem item, int quantity);
    void remove(User user, MenuItem item);
    void clear(User user);
}
