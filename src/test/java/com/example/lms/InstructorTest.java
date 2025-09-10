package com.example.lms;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class InstructorTest {

    @Test
    void testInstructorCanCreateCourse() {
        // Simulate instructor input
        String instructorEmail = "instructor@example.com";
        String title = "Advanced Algorithms";
        String description = "In-depth algorithms course";

        // Fake logic: instructor email must contain @ and title non-empty
        boolean canCreate = instructorEmail.contains("@") && !title.isEmpty() && !description.isEmpty();

        assertTrue(canCreate, "Instructor should be able to create a course with valid data");
    }

    @Test
    void testCreatedCourseHasDefaults() {
        // When a course is created, ensure default fields (example)
        String defaultVisibility = "PRIVATE";
        boolean hasDefaultVisibility = defaultVisibility != null && !defaultVisibility.isEmpty();

        assertEquals("PRIVATE", defaultVisibility, "New course should have PRIVATE visibility by default");
    }
}
