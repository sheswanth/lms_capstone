package com.example.lms.controller;

import com.example.lms.repository.UserRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.stream.Collectors;

@RestController
public class DevDebugController {

    private final UserRepository userRepo;

    public DevDebugController(UserRepository userRepo) {
        this.userRepo = userRepo;
    }

    // Dev-only: lists all users (email + role)
    @GetMapping("/dev/users")
    public Object listUsers() {
        return userRepo.findAll().stream()
                .map(u -> java.util.Map.of(
                        "id", u.getId(),
                        "email", u.getEmail(),
                        "role", u.getRole(),
                        "password", u.getPassword() // 👈 optional, for debug only
                ))
                .collect(Collectors.toList());
    }
}
