package com.example.lms.security;

import org.springframework.stereotype.Component;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

import javax.servlet.http.*;
import java.io.IOException;
import java.util.Collection;

/**
 * On successful form-login this handler redirects users to a role-specific dashboard.
 * Marked @Component so Spring picks it up as a bean for injection.
 */
@Component
public class RoleBasedAuthSuccessHandler implements AuthenticationSuccessHandler {

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException {

        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
        String redirectUrl = "/dashboard"; // fallback

        for (GrantedAuthority auth : authorities) {
            String role = auth.getAuthority(); // e.g. "ROLE_ADMIN"
            if ("ROLE_ADMIN".equals(role)) {
                redirectUrl = "/admin/dashboard";
                break;
            } else if ("ROLE_INSTRUCTOR".equals(role)) {
                redirectUrl = "/instructor/dashboard";
                break;
            } else if ("ROLE_STUDENT".equals(role)) {
                redirectUrl = "/student/dashboard";
                break;
            }
        }

        // Include context path in redirect
        response.sendRedirect(request.getContextPath() + redirectUrl);
    }
}
