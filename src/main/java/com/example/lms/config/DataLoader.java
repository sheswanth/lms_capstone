package com.example.lms.config;

import com.example.lms.model.User;
import com.example.lms.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

@Configuration
public class DataLoader implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataLoader(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        // Change these credentials if you want.
        createIfMissing("admin@example.com", "Admin User", "pass123", "ADMIN");
        createIfMissing("instructor@example.com", "Instructor User", "pass123", "INSTRUCTOR");
        createIfMissing("student@example.com", "Student User", "pass123", "STUDENT");
    }

    private void createIfMissing(String email, String name, String plainPassword, String role) {
        if (userRepository.findByEmail(email).isPresent()) {
            return; // already exists - do nothing
        }
        User u = new User();
        u.setName(name);
        u.setEmail(email);
        u.setPassword(passwordEncoder.encode(plainPassword));
        u.setRole(role.toUpperCase());
        userRepository.save(u);
        System.out.println("Created user: " + email + " / role=" + role);
    }
}
