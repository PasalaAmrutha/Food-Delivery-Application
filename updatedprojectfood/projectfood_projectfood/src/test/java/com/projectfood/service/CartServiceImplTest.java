package com.projectfood.service;

import com.projectfood.entity.CartItem;
import com.projectfood.entity.MenuItem;
import com.projectfood.entity.Restaurant;
import com.projectfood.entity.User;
import com.projectfood.repository.CartRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class CartServiceImplTest {

    @Mock
    private CartRepository repo;

    @InjectMocks
    private CartServiceImpl service;

    private User user;
    private Restaurant restaurant;
    private MenuItem item;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        user = new User();
        user.setId(1L);
        user.setName("John");

        restaurant = new Restaurant();
        restaurant.setId(100L);
        restaurant.setName("Test Resto");

        item = new MenuItem();
        item.setId(200L);
        item.setName("Pizza");
        item.setPrice(250.0);
        item.setRestaurant(restaurant);
    }

    @Test
    void addNewItem_thenUpdateQuantity_recalculatesPrice() {
        // First call: item not in cart → create new CartItem
        when(repo.findByUserAndMenuItem(user, item)).thenReturn(Optional.empty());

        service.addOrIncrement(user, item);

        ArgumentCaptor<CartItem> captor = ArgumentCaptor.forClass(CartItem.class);
        verify(repo).save(captor.capture());

        CartItem saved = captor.getValue();
        assertEquals(1, saved.getQuantity());
        assertEquals(250.0, saved.getPrice());
        assertEquals("Pizza", saved.getItemName());

        // Second call: item exists → increment quantity
        CartItem existing = new CartItem();
        existing.setUser(user);
        existing.setMenuItem(item);
        existing.setRestaurant(restaurant);
        existing.setQuantity(1);
        existing.setPrice(250.0);

        when(repo.findByUserAndMenuItem(user, item)).thenReturn(Optional.of(existing));

        service.addOrIncrement(user, item);

        assertEquals(2, existing.getQuantity());  // incremented
        verify(repo, times(2)).save(any(CartItem.class));
    }

    @Test
    void updateQuantity_changesQuantityCorrectly() {
        CartItem existing = new CartItem();
        existing.setUser(user);
        existing.setMenuItem(item);
        existing.setRestaurant(restaurant);
        existing.setQuantity(1);
        existing.setPrice(250.0);

        when(repo.findByUserAndMenuItem(user, item)).thenReturn(Optional.of(existing));

        service.updateQuantity(user, item, 5);

        assertEquals(5, existing.getQuantity());
        verify(repo).save(existing);
    }

    @Test
    void removeItem_deletesFromRepository() {
        CartItem existing = new CartItem();
        existing.setUser(user);
        existing.setMenuItem(item);

        when(repo.findByUserAndMenuItem(user, item)).thenReturn(Optional.of(existing));

        service.remove(user, item);

        verify(repo).delete(existing);
    }

    @Test
    void clearCart_removesAllForUser() {
        service.clear(user);
        verify(repo).deleteByUser(user);
    }
}
