
package com.example.lms.controller;

import com.example.lms.repository.*;
import com.example.lms.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/charts")
public class ChartsController {

    @Autowired private CourseRepository courseRepo;
    @Autowired private AssignmentRepository assignmentRepo;
    @Autowired private UserRepository userRepo;
    @Autowired private EnrollmentRepository enrollmentRepo;

    @GetMapping("/admin/summary")
    public Map<String,Object> adminSummary(){
        Map<String,Object> m = new HashMap<>();
        m.put("courses", courseRepo.count());
        m.put("assignments", assignmentRepo.count());
        m.put("students", userRepo.findByRoleIgnoreCase("STUDENT").size());
        m.put("faculty", userRepo.findByRoleIgnoreCase("FACULTY").size());
        return m;
    }

    @GetMapping("/faculty/assignments-per-course")
    public Map<String,Object> facultyAssignments(Authentication auth){
        String email = auth.getName();
        List<Course> my = courseRepo.findByInstructorEmail(email);
        List<String> labels = my.stream().map(Course::getTitle).collect(Collectors.toList());
        List<Integer> data = my.stream().map(c -> assignmentRepo.findByCourseId(c.getId()).size()).collect(Collectors.toList());
        Map<String,Object> r = new HashMap<>();
        r.put("labels", labels);
        r.put("data", data);
        return r;
    }

    @GetMapping("/student/summary")
    public Map<String,Object> studentSummary(Authentication auth){
        User s = userRepo.findByEmail(auth.getName()).orElseThrow();
        int courses = enrollmentRepo.findByStudentId(s.getId()).size();
        Map<String,Object> r = new HashMap<>();
        r.put("courses", courses);
        return r;
    }
}
