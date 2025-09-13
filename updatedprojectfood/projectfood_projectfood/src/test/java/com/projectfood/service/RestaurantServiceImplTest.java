package com.projectfood.service;



import com.projectfood.entity.Restaurant;
import com.projectfood.repository.RestaurantRepository;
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
class RestaurantServiceImplTest {

    @Mock
    private RestaurantRepository repo;

    @InjectMocks
    private RestaurantServiceImpl service;

    private Restaurant sample;

    @BeforeEach
    void setUp() {
        sample = new Restaurant();
        sample.setId(1L);
        sample.setName("Spice Hub");
        sample.setDescription("Tasty");
        sample.setCity("Hyderabad");
        sample.setLocation("Madhapur");
        sample.setRating(4.5);
        sample.setImageUrl("http://img");
    }

    @Test
    void save_success_whenNameUnique() {
        when(repo.findByNameContainingIgnoreCase("Spice Hub")).thenReturn(Collections.emptyList());
        when(repo.save(any(Restaurant.class))).thenAnswer(inv -> {
            Restaurant r = inv.getArgument(0);
            r.setId(1L);
            return r;
        });

        Restaurant saved = service.save(sample);
        assertNotNull(saved.getId());
        verify(repo).save(sample);
    }

    @Test
    void save_fails_whenDuplicateName() {
        Restaurant existing = new Restaurant();
        existing.setName("Spice Hub");
        when(repo.findByNameContainingIgnoreCase("Spice Hub")).thenReturn(List.of(existing));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> service.save(sample));
        assertEquals("Restaurant with this name already exists", ex.getMessage());
        verify(repo, never()).save(any());
    }

    @Test
    void search_blankReturnsAll() {
        List<Restaurant> all = List.of(sample);
        when(repo.findAll()).thenReturn(all);

        assertEquals(all, service.search(null));
        assertEquals(all, service.search(""));
    }

    @Test
    void search_byNameSubstring() {
        when(repo.findByNameContainingIgnoreCase("spice")).thenReturn(List.of(sample));
        List<Restaurant> result = service.search("spice");
        assertEquals(1, result.size());
        assertEquals("Spice Hub", result.get(0).getName());
    }

    @Test
    void listByCity_onlyCity() {
        when(repo.findByCityIgnoreCase("Hyderabad")).thenReturn(List.of(sample));
        List<Restaurant> result = service.listByCity("Hyderabad", null);
        assertEquals(1, result.size());
    }

    @Test
    void listByCity_cityAndQuery() {
        when(repo.findByCityIgnoreCaseAndNameContainingIgnoreCase("Hyderabad", "spice"))
                .thenReturn(List.of(sample));
        List<Restaurant> result = service.listByCity("Hyderabad", "spice");
        assertEquals(1, result.size());
    }

    @Test
    void update_success_whenNoDuplicateName() {
        Restaurant toUpdate = new Restaurant();
        toUpdate.setName("New Name");
        toUpdate.setDescription("Desc");
        toUpdate.setCity("Hyd");
        toUpdate.setLocation("Loc");
        toUpdate.setRating(3.0);
        toUpdate.setImageUrl("img");

        when(repo.findById(1L)).thenReturn(Optional.of(sample));
        when(repo.findByNameContainingIgnoreCase("New Name")).thenReturn(Collections.emptyList());
        when(repo.save(any(Restaurant.class))).thenAnswer(inv -> inv.getArgument(0));

        Restaurant updated = service.update(1L, toUpdate);
        assertEquals("New Name", updated.getName());
        verify(repo).save(any(Restaurant.class));
    }

    @Test
    void update_fails_whenChangingToExistingName() {
        Restaurant someoneElse = new Restaurant();
        someoneElse.setName("Taken Name");

        Restaurant incoming = new Restaurant();
        incoming.setName("Taken Name"); // changing name to an existing one

        when(repo.findById(1L)).thenReturn(Optional.of(sample)); // sample has "Spice Hub"
        when(repo.findByNameContainingIgnoreCase("Taken Name")).thenReturn(List.of(someoneElse));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.update(1L, incoming));

        assertEquals("Restaurant with this name already exists", ex.getMessage());
        verify(repo, never()).save(any());
    }

    @Test
    void delete_delegatesToRepo() {
        service.delete(5L);
        verify(repo).deleteById(5L);
    }
}
