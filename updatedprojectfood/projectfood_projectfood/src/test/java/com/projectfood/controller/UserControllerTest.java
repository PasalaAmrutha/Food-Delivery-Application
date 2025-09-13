package com.projectfood.controller;

import com.projectfood.entity.User;
import com.projectfood.service.RestaurantService;
import com.projectfood.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockBean
    private UserService userService;

    @MockBean
    private RestaurantService restaurantService;

    private User user() {
        User u = new User();
        u.setId(1L);
        u.setName("amrutha");
        u.setEmail("a@b.com");
        u.setPassword("pw");
        u.setPhone("999");
        u.setLocation("loc");
        u.setCity("Hyd");
        return u;
    }

    @Test
    void signup_existingUser_showsError() throws Exception {
        when(userService.register(any(User.class)))
                .thenThrow(new IllegalArgumentException("User exists"));

        mvc.perform(post("/signup")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .param("name", "amrutha")
                .param("email", "a@b.com")
                .param("password", "pw")
                .param("phone", "999")
                .param("location", "loc")
                .param("city", "Hyd"))
           .andExpect(status().isOk())
           .andExpect(view().name("signup"))
           .andExpect(model().attribute("error", "User exists"));
    }

    @Test
    void login_invalidCredentials_showsError() throws Exception {
        when(userService.login(anyString(), anyString()))
                .thenThrow(new IllegalArgumentException("Invalid credentials"));

        mvc.perform(post("/login")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .param("name", "amrutha")
                .param("password", "wrong"))
           .andExpect(status().isOk())
           .andExpect(view().name("login"))
           .andExpect(model().attribute("error", "Invalid credentials"));
    }

    @Test
    void login_success_redirectsUserHome() throws Exception {
        when(userService.login(eq("amrutha"), eq("pw"))).thenReturn(user());

        mvc.perform(post("/login")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .param("name", "amrutha")
                .param("password", "pw"))
           .andExpect(status().is3xxRedirection())
           .andExpect(redirectedUrl("/user-home"));
    }

    @Test
    void userCity_requiresLogin_redirectsToLogin() throws Exception {
        mvc.perform(get("/user/city").param("city", "Hyderabad"))
           .andExpect(status().is3xxRedirection())
           .andExpect(redirectedUrl("/login"));
    }

    @Test
    void userCity_loggedIn_filtersByCityAndQuery() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("loggedUser", user());

        when(restaurantService.listByCity(eq("Hyderabad"), eq("spice")))
                .thenReturn(List.of());

        mvc.perform(get("/user/city")
                .session(session)
                .param("city", "Hyderabad")
                .param("q", "spice"))
           .andExpect(status().isOk())
           .andExpect(view().name("city-restaurants"))
           .andExpect(model().attribute("city", "Hyderabad"))
           .andExpect(model().attribute("q", "spice"))
           .andExpect(model().attributeExists("restaurants"));
    }
}
