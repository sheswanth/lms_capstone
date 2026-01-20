
package com.example.lms.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AuthRedirectController {

    @GetMapping("/post-login")
    public String postLogin(Authentication authentication) {
        if (authentication == null) return "redirect:/login";
        boolean isAdmin = hasRole(authentication, "ROLE_ADMIN");
        boolean isFaculty = hasRole(authentication, "ROLE_FACULTY");
        boolean isStudent = hasRole(authentication, "ROLE_STUDENT");

        if (isAdmin) return "redirect:/admin/dashboard";
        if (isFaculty) return "redirect:/faculty/dashboard";
        if (isStudent) return "redirect:/student/dashboard";
        return "redirect:/login?error=role";
    }

    private boolean hasRole(Authentication auth, String role){
        for (GrantedAuthority ga : auth.getAuthorities()) {
            if (role.equals(ga.getAuthority())) return true;
        }
        return false;
    }
}
