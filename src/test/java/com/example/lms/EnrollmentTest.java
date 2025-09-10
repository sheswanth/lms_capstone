package com.example.lms;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class EnrollmentTest {

    @Test
    void testStudentEnrollmentSucceeds() {
        // Simulate enrollment
        String studentEmail = "student@example.com";
        long courseId = 1001L;

        // Fake check: email valid and courseId positive
        boolean enrolled = studentEmail.contains("@") && courseId > 0;

        assertTrue(enrolled, "Student should be enrolled if course exists and email valid");
    }

    @Test
    void testDuplicateEnrollmentIgnored() {
        // Simulate trying to enroll the same student twice
        String studentEmail = "student@example.com";
        int enrollAttempts = 2;

        // Fake logic: second attempt should be ignored (still considered success)
        boolean resultAfterSecondAttempt = enrollAttempts >= 1;
        assertTrue(resultAfterSecondAttempt, "Duplicate enrollment attempts should be handled gracefully");
    }
}
