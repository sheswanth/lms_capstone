
package com.example.lms.controller;

import com.example.lms.model.*;
import com.example.lms.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/student")
public class StudentController {

    @Autowired private UserRepository userRepo;
    @Autowired private CourseRepository courseRepo;
    @Autowired private EnrollmentRepository enrollmentRepo;
    @Autowired private AssignmentRepository assignmentRepo;

    private User me(Authentication auth){ return userRepo.findByEmail(auth.getName()).orElseThrow(); }

    @GetMapping("/dashboard")
    public String dashboard(Authentication auth, Model model) {
        User s = me(auth);
        List<Enrollment> myEnrs = enrollmentRepo.findByStudentId(s.getId());
        model.addAttribute("coursesCount", myEnrs.size());
        int assignments = 0;
        for (Enrollment e : myEnrs) {
            assignments += assignmentRepo.findByCourseId(e.getCourse().getId()).size();
        }
        model.addAttribute("assignmentsCount", assignments);
        model.addAttribute("username", s.getEmail());
        return "student_dashboard";
    }

    // ---- Courses ----
    @GetMapping("/courses")
    public String courses(Authentication auth, Model model){
        User s = me(auth);
        List<Enrollment> myEnrs = enrollmentRepo.findByStudentId(s.getId());
        model.addAttribute("enrollments", myEnrs);
        model.addAttribute("allCourses", courseRepo.findAll());
        model.addAttribute("active","courses");
        model.addAttribute("username", s.getEmail());
        return "student_courses";
    }

    @PostMapping("/courses/{courseId}/enroll")
    public String enroll(Authentication auth, @PathVariable Long courseId){
        User s = me(auth);
        Course c = courseRepo.findById(courseId).orElse(null);
        if(c!=null){
            Enrollment e = new Enrollment();
            e.setCourse(c); e.setStudent(s);
            enrollmentRepo.save(e);
        }
        return "redirect:/student/courses";
    }

    @PostMapping("/courses/{enrollmentId}/unenroll")
    public String unenroll(Authentication auth, @PathVariable Long enrollmentId){
        enrollmentRepo.deleteById(enrollmentId);
        return "redirect:/student/courses";
    }

    // ---- Assignments ----
    @GetMapping("/assignments")
    public String assignments(Authentication auth, Model model){
        User s = me(auth);
        List<Enrollment> myEnrs = enrollmentRepo.findByStudentId(s.getId());
        List<Course> myCourses = myEnrs.stream().map(Enrollment::getCourse).collect(Collectors.toList());
        model.addAttribute("assignments", assignmentRepo.findByCourseIn(myCourses));
        model.addAttribute("active","assignments");
        model.addAttribute("username", s.getEmail());
        return "student_assignments";
    }
}
