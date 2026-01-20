
package com.example.lms.controller;

import com.example.lms.model.*;
import com.example.lms.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminCrudController {

    @Autowired private UserRepository userRepo;
    @Autowired private CourseRepository courseRepo;
    @Autowired private AssignmentRepository assignmentRepo;
    @Autowired private QuizRepository quizRepo;
    @Autowired private PasswordEncoder encoder;

    // ---------- STUDENTS ----------
    @GetMapping("/students")
    public String students(Model model) {
        List<User> students = userRepo.findByRoleIgnoreCase("STUDENT");
        model.addAttribute("students", students);
        model.addAttribute("newStudent", new User());
        return "admin_students";
    }

    @PostMapping("/students")
    public String createStudent(@ModelAttribute("newStudent") User u) {
        u.setRole("STUDENT");
        if (u.getPassword() == null || u.getPassword().isEmpty()) {
            u.setPassword("student123");
        }
        u.setPassword(encoder.encode(u.getPassword()));
        userRepo.save(u);
        return "redirect:/admin/students";
    }

    @PostMapping("/students/{id}/delete")
    public String deleteStudent(@PathVariable Long id) {
        userRepo.deleteById(id);
        return "redirect:/admin/students";
    }

    @PostMapping("/students/{id}/update")
    public String updateStudent(@PathVariable Long id, @RequestParam String name, @RequestParam String email) {
        User u = userRepo.findById(id).orElseThrow();
        u.setName(name);
        u.setEmail(email);
        userRepo.save(u);
        return "redirect:/admin/students";
    }

    // ---------- INSTRUCTORS ----------
    @GetMapping("/instructors")
    public String instructors(Model model) {
        List<User> instructors = userRepo.findByRoleIgnoreCase("FACULTY");
        model.addAttribute("instructors", instructors);
        model.addAttribute("newInstructor", new User());
        return "admin_instructors";
    }

    @PostMapping("/instructors")
    public String createInstructor(@ModelAttribute("newInstructor") User u) {
        u.setRole("FACULTY");
        if (u.getPassword() == null || u.getPassword().isEmpty()) {
            u.setPassword("faculty123");
        }
        u.setPassword(encoder.encode(u.getPassword()));
        userRepo.save(u);
        return "redirect:/admin/instructors";
    }

    @PostMapping("/instructors/{id}/delete")
    public String deleteInstructor(@PathVariable Long id) {
        userRepo.deleteById(id);
        return "redirect:/admin/instructors";
    }

    @PostMapping("/instructors/{id}/update")
    public String updateInstructor(@PathVariable Long id, @RequestParam String name, @RequestParam String email) {
        User u = userRepo.findById(id).orElseThrow();
        u.setName(name);
        u.setEmail(email);
        userRepo.save(u);
        return "redirect:/admin/instructors";
    }

    // ---------- COURSES ----------
    @GetMapping("/courses")
    public String courses(Model model) {
        model.addAttribute("courses", courseRepo.findAll());
        model.addAttribute("newCourse", new Course());
        model.addAttribute("facultyList", userRepo.findByRoleIgnoreCase("FACULTY"));
        return "admin_courses";
    }

    @PostMapping("/courses")
    public String createCourse(@ModelAttribute("newCourse") Course c) {
        courseRepo.save(c);
        return "redirect:/admin/courses";
    }

    @PostMapping("/courses/{id}/delete")
    public String deleteCourse(@PathVariable Long id) {
        courseRepo.deleteById(id);
        return "redirect:/admin/courses";
    }

    @PostMapping("/courses/{id}/update")
    public String updateCourse(@PathVariable Long id, @RequestParam String title,
                               @RequestParam String description, @RequestParam(required=false) String instructorEmail) {
        Course c = courseRepo.findById(id).orElseThrow();
        c.setTitle(title);
        c.setDescription(description);
        c.setInstructorEmail(instructorEmail);
        courseRepo.save(c);
        return "redirect:/admin/courses";
    }

    // ---------- ASSIGNMENTS ----------
    @GetMapping("/assignments")
    public String assignments(Model model) {
        model.addAttribute("assignments", assignmentRepo.findAll());
        model.addAttribute("courses", courseRepo.findAll());
        model.addAttribute("newAssignment", new Assignment());
        return "admin_assignments";
    }

    @PostMapping("/assignments")
    public String createAssignment(@RequestParam String title, @RequestParam String description, @RequestParam Long courseId) {
        Course c = courseRepo.findById(courseId).orElseThrow();
        Assignment a = new Assignment();
        a.setTitle(title);
        a.setDescription(description);
        a.setCourse(c);
        assignmentRepo.save(a);
        return "redirect:/admin/assignments";
    }

    @PostMapping("/assignments/{id}/delete")
    public String deleteAssignment(@PathVariable Long id) {
        assignmentRepo.deleteById(id);
        return "redirect:/admin/assignments";
    }

    @PostMapping("/assignments/{id}/update")
    public String updateAssignment(@PathVariable Long id,
                                   @RequestParam String title,
                                   @RequestParam String description) {
        Assignment a = assignmentRepo.findById(id).orElseThrow();
        a.setTitle(title);
        a.setDescription(description);
        assignmentRepo.save(a);
        return "redirect:/admin/assignments";
    }

    // ---------- QUIZZES ----------
    @GetMapping("/quizzes")
    public String quizzes(Model model) {
        model.addAttribute("quizzes", quizRepo.findAll());
        model.addAttribute("courses", courseRepo.findAll());
        return "admin_quizzes";
    }

    @PostMapping("/quizzes")
    public String createQuiz(@RequestParam String title, @RequestParam String description, @RequestParam Long courseId) {
        Course c = courseRepo.findById(courseId).orElseThrow();
        Quiz q = new Quiz();
        q.setTitle(title);
        q.setDescription(description);
        q.setCourse(c);
        quizRepo.save(q);
        return "redirect:/admin/quizzes";
    }

    @PostMapping("/quizzes/{id}/delete")
    public String deleteQuiz(@PathVariable Long id) {
        quizRepo.deleteById(id);
        return "redirect:/admin/quizzes";
    }

    @PostMapping("/quizzes/{id}/update")
    public String updateQuiz(@PathVariable Long id,
                             @RequestParam String title,
                             @RequestParam String description) {
        Quiz q = quizRepo.findById(id).orElseThrow();
        q.setTitle(title);
        q.setDescription(description);
        quizRepo.save(q);
        return "redirect:/admin/quizzes";
    }
}
