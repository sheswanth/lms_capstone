package com.example.lms.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class InstructorController {

    @GetMapping("/instructor/dashboard")
    public String instructorDashboard() {
        return "instructor-dashboard";
    }
}
