package com.projectfood.controller;

import com.projectfood.entity.Restaurant;
import com.projectfood.service.RestaurantService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RestaurantController.class)
class RestaurantControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockBean
    private RestaurantService service;

    private Restaurant r() {
        Restaurant r = new Restaurant();
        r.setId(10L);
        r.setName("Spice Hub");
        r.setDescription("desc");
        r.setCity("Hyderabad");
        r.setLocation("Loc");
        r.setRating(4.2);
        r.setImageUrl("img");
        return r;
    }

    @Test
    void listAll_foundBySearch_ok() throws Exception {
        when(service.search("spice")).thenReturn(List.of(r()));

        mvc.perform(get("/restaurants/list").param("q", "spice"))
           .andExpect(status().isOk())
           .andExpect(view().name("view-restaurants"))
           .andExpect(model().attributeExists("restaurants"))
           .andExpect(model().attribute("q", "spice"))
           .andExpect(model().attributeDoesNotExist("error"));
    }

    @Test
    void listAll_notFound_setsError() throws Exception {
        when(service.search("nothing")).thenReturn(List.of());

        mvc.perform(get("/restaurants/list").param("q", "nothing"))
           .andExpect(status().isOk())
           .andExpect(view().name("view-restaurants"))
           .andExpect(model().attribute("error", "No restaurants found"))
           .andExpect(model().attribute("restaurants", hasSize(0)));
    }

    @Test
    void create_duplicateName_showsFormWithError() throws Exception {
        when(service.save(any(Restaurant.class)))
                .thenThrow(new IllegalArgumentException("Restaurant with this name already exists"));

        mvc.perform(post("/restaurants")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .param("name", "Spice Hub")
                .param("description", "desc")
                .param("city", "Hyd")
                .param("location", "Loc")
                .param("rating", "4.5")
                .param("imageUrl", "http://img"))
           .andExpect(status().isOk())
           .andExpect(view().name("restaurant-form"))
           .andExpect(model().attribute("formTitle", "Add New Restaurant"))
           .andExpect(model().attribute("error", "Restaurant with this name already exists"));
    }

    @Test
    void create_success_redirectsToList() throws Exception {
        when(service.save(any(Restaurant.class))).thenReturn(r());

        mvc.perform(post("/restaurants")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .param("name", "New R")
                .param("description", "desc")
                .param("city", "Hyd")
                .param("location", "Loc")
                .param("rating", "4.5")
                .param("imageUrl", "http://img"))
           .andExpect(status().is3xxRedirection())
           .andExpect(redirectedUrl("/restaurants/list"));
    }

    @Test
    void edit_existingRendersForm() throws Exception {
        when(service.get(10L)).thenReturn(Optional.of(r()));

        mvc.perform(get("/restaurants/{id}/edit", 10))
           .andExpect(status().isOk())
           .andExpect(view().name("restaurant-form"))
           .andExpect(model().attributeExists("restaurant"))
           .andExpect(model().attribute("formTitle", "Update Restaurant"));
    }

    @Test
    void update_duplicateName_showsError() throws Exception {
        Mockito.doThrow(new IllegalArgumentException("Restaurant with this name already exists"))
               .when(service).update(eq(10L), any(Restaurant.class));

        mvc.perform(post("/restaurants/{id}/update", 10)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .param("name", "Taken")
                .param("description", "desc")
                .param("city", "Hyd")
                .param("location", "Loc")
                .param("rating", "4.5")
                .param("imageUrl", "http://img"))
           .andExpect(status().isOk())
           .andExpect(view().name("restaurant-form"))
           .andExpect(model().attribute("formTitle", "Update Restaurant"))
           .andExpect(model().attribute("error", "Restaurant with this name already exists"));
    }

    @Test
    void update_success_redirectsToList() throws Exception {
        when(service.update(eq(10L), any(Restaurant.class))).thenReturn(r());

        mvc.perform(post("/restaurants/{id}/update", 10)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .param("name", "Updated")
                .param("description", "desc")
                .param("city", "Hyd")
                .param("location", "Loc")
                .param("rating", "4.0")
                .param("imageUrl", "http://img"))
           .andExpect(status().is3xxRedirection())
           .andExpect(redirectedUrl("/restaurants/list"));
    }

    @Test
    void delete_redirectsToList() throws Exception {
        doNothing().when(service).delete(10L);

        mvc.perform(post("/restaurants/{id}/delete", 10))
           .andExpect(status().is3xxRedirection())
           .andExpect(redirectedUrl("/restaurants/list"));
    }
}
