package com.example.lms.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    @Autowired(required = false)
    private JwtRequestFilter jwtRequestFilter; // optional: may be null if you don't use JWT

    @Autowired
    private RoleBasedAuthSuccessHandler roleBasedAuthSuccessHandler;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // Permit static resources and public endpoints
                .authorizeRequests(authorize -> authorize
                        .antMatchers(
                                "/css/**", "/js/**", "/images/**",
                                "/login", "/register", "/error",
                                "/", "/static/**", "/favicon.ico"
                        ).permitAll()
                        .antMatchers("/admin/**").hasRole("ADMIN")
                        .anyRequest().authenticated()
                )

                // form login configuration -> default Spring login processing at POST /login
                .formLogin(form -> form
                        .loginPage("/login")
                        .permitAll()
                        .successHandler(roleBasedAuthSuccessHandler)
                )

                // logout config
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                )

                // keep CSRF enabled (recommended for form login)
                .csrf().and();

        // Add JWT filter if provided — the filter must *not* block form-login requests when no token present.
        if (jwtRequestFilter != null) {
            http.addFilterBefore(jwtRequestFilter, UsernamePasswordAuthenticationFilter.class);
        }

        // Allow H2 console frames during development
        http.headers().frameOptions().disable();

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }
}
