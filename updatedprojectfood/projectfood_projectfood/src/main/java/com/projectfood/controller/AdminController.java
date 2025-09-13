package com.projectfood.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AdminController {

    @GetMapping("/admin")
    public String adminDashboard(HttpSession session) {
        if (session.getAttribute("adminLoggedIn") != null) {
            return "admin";
        }
        return "admin-login";
    }

    @GetMapping("/adminlogin")
    public String adminLoginPage(HttpSession session) {
        if (session.getAttribute("adminLoggedIn") != null) {
            return "redirect:/admin";
        }
        return "admin-login";
    }

    @PostMapping("/adminlogin")
    public String login(@RequestParam String username, @RequestParam String password, 
                        HttpSession session, Model model) {
        if ("admin".equals(username) && "admin".equals(password)) {
            session.setAttribute("adminLoggedIn", true);
            return "redirect:/admin";
        } else {
            model.addAttribute("error", "Admin credentials are not matched");
            return "admin-login";
        }
    }

    @GetMapping("/admin/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/adminlogin";
    }


}
