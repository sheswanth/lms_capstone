
package com.example.lms.controller;

import com.example.lms.model.*;
import com.example.lms.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/faculty")
public class FacultyController {

    @Autowired private CourseRepository courseRepo;
    @Autowired private AssignmentRepository assignmentRepo;
    @Autowired private UserRepository userRepo;

    private String currentEmail(Authentication auth){ return auth.getName(); }
    private User currentUser(Authentication auth){ return userRepo.findByEmail(auth.getName()).orElseThrow(); }

    @GetMapping("/dashboard")
    public String dashboard(Authentication auth, Model model) {
        String email = currentEmail(auth);
        List<Course> myCourses = courseRepo.findByInstructorEmail(email);
        model.addAttribute("coursesCount", myCourses.size());
        int assignments = 0;
        for (Course c : myCourses) assignments += assignmentRepo.findByCourseId(c.getId()).size();
        model.addAttribute("assignmentsCount", assignments);
        model.addAttribute("username", email);
        return "faculty_dashboard";
    }

    // ---- Courses ----
    @GetMapping("/courses")
    public String courses(Authentication auth, Model model){
        String email = currentEmail(auth);
        model.addAttribute("courses", courseRepo.findByInstructorEmail(email));
        model.addAttribute("newCourse", new Course());
        model.addAttribute("active","courses");
        model.addAttribute("username", email);
        return "faculty_courses";
    }

    @PostMapping("/courses")
    public String addCourse(Authentication auth, @ModelAttribute("newCourse") Course c){
        c.setInstructorEmail(currentEmail(auth));
        courseRepo.save(c);
        return "redirect:/faculty/courses";
    }

    @PostMapping("/courses/{id}/update")
    public String updateCourse(Authentication auth, @PathVariable Long id,
                               @RequestParam String title, @RequestParam String description){
        Course c = courseRepo.findById(id).orElseThrow();
        if(!currentEmail(auth).equals(c.getInstructorEmail())) return "redirect:/faculty/courses";
        c.setTitle(title); c.setDescription(description);
        courseRepo.save(c);
        return "redirect:/faculty/courses";
    }

    @PostMapping("/courses/{id}/delete")
    public String deleteCourse(Authentication auth, @PathVariable Long id){
        Course c = courseRepo.findById(id).orElse(null);
        if(c!=null && currentEmail(auth).equals(c.getInstructorEmail())){
            courseRepo.deleteById(id);
        }
        return "redirect:/faculty/courses";
    }

    // ---- Assignments ----
    @GetMapping("/assignments")
    public String assignments(Authentication auth, Model model){
        String email = currentEmail(auth);
        List<Course> myCourses = courseRepo.findByInstructorEmail(email);
        model.addAttribute("courses", myCourses);
        model.addAttribute("assignments", assignmentRepo.findByCourseIn(myCourses));
        model.addAttribute("active","assignments");
        model.addAttribute("username", email);
        return "faculty_assignments";
    }

    @PostMapping("/assignments")
    public String addAssignment(Authentication auth,
                                @RequestParam Long courseId,
                                @RequestParam String title,
                                @RequestParam String description){
        Course c = courseRepo.findById(courseId).orElseThrow();
        if(!currentEmail(auth).equals(c.getInstructorEmail())) return "redirect:/faculty/assignments";
        Assignment a = new Assignment();
        a.setTitle(title); a.setDescription(description); a.setCourse(c);
        assignmentRepo.save(a);
        return "redirect:/faculty/assignments";
    }

    @PostMapping("/assignments/{id}/update")
    public String updateAssignment(Authentication auth, @PathVariable Long id,
                                   @RequestParam String title,
                                   @RequestParam String description){
        Assignment a = assignmentRepo.findById(id).orElseThrow();
        Course c = a.getCourse();
        if(c!=null && currentEmail(auth).equals(c.getInstructorEmail())){
            a.setTitle(title); a.setDescription(description);
            assignmentRepo.save(a);
        }
        return "redirect:/faculty/assignments";
    }

    @PostMapping("/assignments/{id}/delete")
    public String deleteAssignment(Authentication auth, @PathVariable Long id){
        Assignment a = assignmentRepo.findById(id).orElse(null);
        if(a!=null && a.getCourse()!=null && currentEmail(auth).equals(a.getCourse().getInstructorEmail())){
            assignmentRepo.deleteById(id);
        }
        return "redirect:/faculty/assignments";
    }
}
