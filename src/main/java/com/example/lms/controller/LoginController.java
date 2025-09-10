package com.example.lms.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

    // show custom login page (GET /signin)
    @GetMapping("/signin")
    public String signin() {
        return "signin"; // return the Thymeleaf template name signin.html
    }
}
