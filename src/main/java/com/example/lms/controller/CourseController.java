package com.example.lms.controller;

import com.example.lms.model.Course;
import com.example.lms.model.User;
import com.example.lms.repository.UserRepository;
import com.example.lms.service.CourseService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseService courseService;
    private final UserRepository userRepository;

    public CourseController(CourseService courseService, UserRepository userRepository) {
        this.courseService = courseService;
        this.userRepository = userRepository;
    }

    // GET /api/courses -> all courses
    @GetMapping
    public ResponseEntity<List<Course>> getAllCourses() {
        List<Course> all = courseService.findAll();
        return ResponseEntity.ok(all);
    }

    // GET /api/courses/my-courses -> courses for authenticated student
    @GetMapping("/my-courses")
    public ResponseEntity<List<Course>> getMyCourses(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String email = authentication.getName();
        Optional<User> maybeUser = userRepository.findByEmail(email);
        if (maybeUser.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        User user = maybeUser.get();

        // If student, return courses they are enrolled in.
        // If instructor, return courses they instruct.
        // If admin, return all courses (or you can decide different behavior).
        String role = user.getRole() != null ? user.getRole().toUpperCase() : "";
        if ("STUDENT".equals(role)) {
            List<Course> courses = courseService.findCoursesForStudent(user.getId());
            return ResponseEntity.ok(courses);
        } else if ("INSTRUCTOR".equals(role)) {
            List<Course> courses = courseService.findCoursesByInstructor(user.getId());
            return ResponseEntity.ok(courses);
        } else { // ADMIN or other
            List<Course> courses = courseService.findAll();
            return ResponseEntity.ok(courses);
        }
    }

    // GET /api/courses/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Course> getCourse(@PathVariable Long id) {
        Optional<Course> c = courseService.findById(id);
        return c.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    /**
     * POST /api/courses
     * Create a course. Only users with role ADMIN or INSTRUCTOR may create courses.
     *
     * Request body should be a JSON Course (title, description, optional instructorEmail or instructorId
     * depending on your Course model). This method performs a simple role check and then delegates to the service.
     */
    @PostMapping
    public ResponseEntity<?> createCourse(@RequestBody Course course, Authentication authentication) {
        // require authentication
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Authentication required");
        }

        // check role: must be ADMIN or INSTRUCTOR
        Set<String> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());
        // Spring prefixes roles with "ROLE_"
        boolean isAdmin = roles.contains("ROLE_ADMIN");
        boolean isInstructor = roles.contains("ROLE_INSTRUCTOR");
        if (!isAdmin && !isInstructor) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Only ADMIN or INSTRUCTOR may create courses");
        }

        // Optionally link instructor by email if provided in request (depends on your Course model)
        if (course.getInstructorEmail() != null && !course.getInstructorEmail().isBlank()) {
            Optional<User> inst = userRepository.findByEmail(course.getInstructorEmail());
            inst.ifPresent(user -> {
                // set instructor email/other fields as needed by your Course entity
                course.setInstructorEmail(user.getEmail());
            });
        }

        Course saved = courseService.createCourse(course);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }
}
