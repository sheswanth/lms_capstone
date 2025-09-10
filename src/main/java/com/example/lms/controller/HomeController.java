package com.example.lms.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Simple home mapping: if user authenticated, redirect to role-specific dashboard.
 * If not authenticated, send to /signin.
 */
@Controller
public class HomeController {

    @GetMapping("/")
    public String root(Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) {
            return "redirect:/signin";
        }

        // redirect logged-in users based on role
        boolean isAdmin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        boolean isInstructor = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_INSTRUCTOR"));
        boolean isStudent = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_STUDENT"));

        if (isAdmin) return "redirect:/admin/dashboard";
        if (isInstructor) return "redirect:/instructor/dashboard";
        if (isStudent) return "redirect:/student/dashboard";

        return "redirect:/signin";
    }
}
