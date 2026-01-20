package com.example.lms.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Set;

@Component
public class RoleBasedAuthSuccessHandler implements AuthenticationSuccessHandler {

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication)
            throws IOException, ServletException {

        // ✅ Get selected role from form
        String selectedRole = request.getParameter("role");
        Set<String> roles = AuthorityUtils.authorityListToSet(authentication.getAuthorities());

        if (selectedRole != null && !selectedRole.isEmpty()) {
            selectedRole = "ROLE_" + selectedRole.toUpperCase();

            // Redirect only if selected role matches the user’s actual role
            if (roles.contains(selectedRole)) {
                switch (selectedRole) {
                    case "ROLE_ADMIN":
                        response.sendRedirect("/admin/dashboard");
                        return;
                    case "ROLE_FACULTY":
                        response.sendRedirect("/faculty/dashboard");
                        return;
                    case "ROLE_STUDENT":
                        response.sendRedirect("/student/dashboard");
                        return;
                }
            }
        }

        // If mismatch or unknown
        response.sendRedirect("/login?error=true");
    }
}
