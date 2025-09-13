package com.projectfood.service;

import com.projectfood.entity.MenuItem;
import com.projectfood.entity.Restaurant;
import com.projectfood.repository.MenuItemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MenuItemServiceImplTest {

    @Mock
    private MenuItemRepository repo;

    @InjectMocks
    private MenuItemServiceImpl service;

    private Restaurant restaurant;
    private MenuItem sample;

    @BeforeEach
    void setUp() {
        restaurant = new Restaurant();
        restaurant.setId(1L);
        restaurant.setName("Test Restaurant");

        sample = new MenuItem();
        sample.setId(10L);
        sample.setName("Pizza");
        sample.setDescription("Cheese Pizza");
        sample.setPrice(200.0);
        sample.setRestaurant(restaurant);
    }

    @Test
    void save_success_whenNameUnique() {
        when(repo.existsByNameIgnoreCaseAndRestaurant_Id("Pizza", 1L)).thenReturn(false);
        when(repo.save(any(MenuItem.class))).thenAnswer(inv -> {
            MenuItem m = inv.getArgument(0);
            m.setId(10L);
            return m;
        });

        MenuItem saved = service.save(sample);
        assertNotNull(saved.getId());
        verify(repo).save(sample);
    }

    @Test
    void save_fails_whenDuplicateName() {
        when(repo.existsByNameIgnoreCaseAndRestaurant_Id("Pizza", 1L)).thenReturn(true);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.save(sample));

        assertEquals("Menu item with this name already exists in the restaurant", ex.getMessage());
        verify(repo, never()).save(any());
    }

    @Test
    void search_blankReturnsAll() {
        List<MenuItem> all = List.of(sample);
        when(repo.findAll()).thenReturn(all);

        assertEquals(all, service.search(null));
        assertEquals(all, service.search(""));
    }

    @Test
    void search_byNameSubstring() {
        when(repo.findByNameContainingIgnoreCase("pizza")).thenReturn(List.of(sample));

        List<MenuItem> result = service.search("pizza");

        assertEquals(1, result.size());
        assertEquals("Pizza", result.get(0).getName());
    }

    @Test
    void update_success_whenNoDuplicateName() {
        MenuItem toUpdate = new MenuItem();
        toUpdate.setName("Burger");
        toUpdate.setDescription("Veg Burger");
        toUpdate.setPrice(150.0);
        toUpdate.setRestaurant(restaurant);

        when(repo.findById(10L)).thenReturn(Optional.of(sample));
        when(repo.existsByNameIgnoreCaseAndRestaurant_IdAndIdNot("Burger", 1L, 10L)).thenReturn(false);
        when(repo.save(any(MenuItem.class))).thenAnswer(inv -> inv.getArgument(0));

        MenuItem updated = service.update(10L, toUpdate);

        assertEquals("Burger", updated.getName());
        verify(repo).save(any(MenuItem.class));
    }

    @Test
    void update_fails_whenChangingToExistingName() {
        MenuItem incoming = new MenuItem();
        incoming.setName("Pizza");
        incoming.setDescription("Another Pizza");
        incoming.setPrice(250.0);
        incoming.setRestaurant(restaurant);

        when(repo.findById(10L)).thenReturn(Optional.of(sample));
        when(repo.existsByNameIgnoreCaseAndRestaurant_IdAndIdNot("Pizza", 1L, 10L)).thenReturn(true);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.update(10L, incoming));

        assertEquals("Menu item with this name already exists in the restaurant", ex.getMessage());
        verify(repo, never()).save(any());
    }

    @Test
    void delete_delegatesToRepo() {
        service.delete(5L);
        verify(repo).deleteById(5L);
    }
}
