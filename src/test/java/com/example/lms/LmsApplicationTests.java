package com.example.lms;

import com.example.lms.security.CustomUserDetailsService;
import com.example.lms.security.JwtRequestFilter;
import com.example.lms.security.JwtUtil;
import com.example.lms.security.RoleBasedAuthSuccessHandler;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

/**
 * Context load test that mocks security-related beans so Spring can start in tests.
 */
@SpringBootTest
class LmsApplicationTests {

    // Mock these so AuthController / SecurityConfig can be autowired during tests
    @MockBean
    private JwtUtil jwtUtil;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @MockBean
    private JwtRequestFilter jwtRequestFilter;

    @MockBean
    private RoleBasedAuthSuccessHandler roleBasedAuthSuccessHandler;

    @Test
    void contextLoads() {
        // empty - just ensuring context loads
    }
}
