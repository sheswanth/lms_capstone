package com.example.lms.controller;

import com.example.lms.model.Course;
import com.example.lms.model.User;
import com.example.lms.repository.UserRepository;
import com.example.lms.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/courses")
public class CourseController {

    @Autowired
    private CourseService courseService;

    @Autowired
    private UserRepository userRepository;

    // ✅ Get all courses
    @GetMapping
    public ResponseEntity<List<Course>> getAllCourses() {
        List<Course> all = courseService.findAll();
        return ResponseEntity.ok(all);
    }

    // ✅ Get logged-in student's courses
    @GetMapping("/my-courses")
    public ResponseEntity<List<Course>> getMyCourses(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String email = authentication.getName();
        Optional<User> userOpt = userRepository.findByEmail(email);

        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        User user = userOpt.get();
        List<Course> myCourses;

        if ("ROLE_STUDENT".equalsIgnoreCase(user.getRole())) {
            myCourses = courseService.findCoursesForStudent(user);
        } else if ("ROLE_FACULTY".equalsIgnoreCase(user.getRole())) {
            myCourses = courseService.findCoursesByInstructor(user);
        } else {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(myCourses);
    }

    // ✅ Get course by ID
    @GetMapping("/{id}")
    public ResponseEntity<Course> getCourse(@PathVariable Long id) {
        Optional<Course> course = courseService.findById(id);
        return course.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    // ✅ Create a new course (only ADMIN or FACULTY)
    @PostMapping
    public ResponseEntity<?> createCourse(@RequestBody Course course, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String email = authentication.getName();
        Optional<User> userOpt = userRepository.findByEmail(email);

        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        User user = userOpt.get();

        if (!("ROLE_ADMIN".equalsIgnoreCase(user.getRole()) || "ROLE_FACULTY".equalsIgnoreCase(user.getRole()))) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Only Admin or Faculty can create courses.");
        }

        Course created = courseService.createCourse(course, user);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
}
