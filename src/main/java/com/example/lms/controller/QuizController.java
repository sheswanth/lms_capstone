package com.example.lms.controller;

import com.example.lms.model.Quiz;
import com.example.lms.model.Course;
import com.example.lms.repository.QuizRepository;
import com.example.lms.repository.CourseRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/quizzes")
public class QuizController {

    private final QuizRepository repo;
    private final CourseRepository courseRepo;

    public QuizController(QuizRepository repo, CourseRepository courseRepo) {
        this.repo = repo;
        this.courseRepo = courseRepo;
    }

    // --- GET all quizzes ---
    @GetMapping
    public List<Quiz> getAll() {
        return repo.findAll();
    }

    // --- GET quizzes by course ---
    @GetMapping("/course/{courseId}")
    public List<Quiz> getByCourse(@PathVariable Long courseId) {
        return repo.findByCourse_Id(courseId);
    }

    // --- CREATE quiz ---
    @PostMapping
    public Quiz create(@RequestBody Quiz q) {
        Course c = courseRepo.findById(q.getCourse().getId())
                .orElseThrow(() -> new RuntimeException("Course not found"));
        q.setCourse(c);
        return repo.save(q);
    }
}
