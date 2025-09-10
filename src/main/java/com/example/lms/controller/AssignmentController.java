package com.example.lms.controller;

import com.example.lms.model.Assignment;
import com.example.lms.model.Course;
import com.example.lms.repository.AssignmentRepository;
import com.example.lms.repository.CourseRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/assignments")
public class AssignmentController {

    private final AssignmentRepository repo;
    private final CourseRepository courseRepo;

    public AssignmentController(AssignmentRepository repo, CourseRepository courseRepo) {
        this.repo = repo;
        this.courseRepo = courseRepo;
    }

    // --- GET all assignments ---
    @GetMapping
    public List<Assignment> getAll() {
        return repo.findAll();
    }

    // --- GET assignments by course ---
    @GetMapping("/course/{courseId}")
    public List<Assignment> getByCourse(@PathVariable Long courseId) {
        return repo.findByCourse_Id(courseId); // ✅ Uses repository query
    }

    // --- CREATE new assignment ---
    @PostMapping
    public Assignment create(@RequestBody Assignment a) {
        Course c = courseRepo.findById(a.getCourse().getId())
                .orElseThrow(() -> new RuntimeException("Course not found"));
        a.setCourse(c);
        return repo.save(a);
    }
}
