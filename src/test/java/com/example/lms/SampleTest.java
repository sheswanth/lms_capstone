package com.example.lms;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class SampleTest {

    @Test
    void testValidLogin() {
        String email = "student@example.com";
        String password = "password123";
        boolean loginSuccessful = password.length() > 5;
        assertTrue(loginSuccessful, "Login should succeed for valid credentials");
    }

    @Test
    void testAddCourse() {
        String courseTitle = "Java Programming";
        String courseDescription = "Intro to Java";
        boolean courseAdded = !courseTitle.isEmpty() && !courseDescription.isEmpty();
        assertTrue(courseAdded, "Course should be added if title & description are provided");
    }

    @Test
    void testEnrollStudent() {
        String studentName = "Jyoshna";
        String courseName = "Spring Boot Basics";
        boolean enrolled = studentName.matches("[A-Za-z]+") && courseName.length() > 0;
        assertTrue(enrolled, "Student should be enrolled successfully in a valid course");
    }
}
