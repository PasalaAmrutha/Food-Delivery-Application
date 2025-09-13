package com.projectfood.controller;

import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.ui.Model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class AdminControllerTest {

    private AdminController adminController;
    private HttpSession session;
    private Model model;

    @BeforeEach
    void setUp() {
        adminController = new AdminController();
        session = mock(HttpSession.class);
        model = mock(Model.class);
    }

    @Test
    void testAdminLoginSuccess() {
        String view = adminController.login("admin", "admin", session, model);
        verify(session).setAttribute("adminLoggedIn", true);
        assertEquals("redirect:/admin", view);
    }

    @Test
    void testAdminLoginFailure() {
        String view = adminController.login("wrong", "wrong", session, model);
        verify(model).addAttribute(eq("error"), eq("Admin credentials are not matched"));
        assertEquals("admin-login", view);
    }

    @Test
    void testAdminLogout() {
        String view = adminController.logout(session);
        verify(session).invalidate();
        assertEquals("redirect:/adminlogin", view);
    }
}
