package com.example.lms.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/home-login")
    public String loginPage() {
        return "login"; // this shows login.html
    }

    @GetMapping("/access-denied")
    public String accessDenied() {
        return "access_denied";
    }
}
