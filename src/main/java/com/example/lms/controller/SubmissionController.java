
package com.example.lms.controller;

import com.example.lms.model.*;
import com.example.lms.repository.*;
import com.example.lms.service.FileStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.MalformedURLException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

@Controller
public class SubmissionController {

    @Autowired
    private SubmissionRepository submissionRepo;
    @Autowired
    private AssignmentRepository assignmentRepo;
    @Autowired
    private UserRepository userRepo;
    @Autowired
    private CourseRepository courseRepo;
    @Autowired
    private FileStorageService storage;

    private User me(Authentication auth) {
        return userRepo.findByEmail(auth.getName()).orElseThrow();
    }

    // Student submits an assignment
    @PostMapping("/student/assignments/{assignmentId}/submit")
    public String submit(Authentication auth, @PathVariable Long assignmentId, @RequestParam("file") MultipartFile file) throws Exception {
        User s = me(auth);
        Assignment a = assignmentRepo.findById(assignmentId).orElseThrow();
        if (submissionRepo.existsByStudentIdAndAssignmentId(s.getId(), assignmentId)) {
            // ignore duplicate, or we could update
        }
        String stored = storage.save(file, "A" + assignmentId + "_S" + s.getId());
        Submission sub = new Submission();
        sub.setAssignment(a);
        sub.setStudent(s);
        sub.setFilename(stored);
        sub.setOriginalFilename(file.getOriginalFilename());
        sub.setSubmittedAt(LocalDateTime.now());
        submissionRepo.save(sub);
        return "redirect:/student/assignments";
    }

    // Faculty: view submissions for an assignment
    @GetMapping("/faculty/assignments/{assignmentId}/submissions")
    public String viewSubmissions(Authentication auth, @PathVariable Long assignmentId, Model model) {
        Assignment a = assignmentRepo.findById(assignmentId).orElseThrow();
        model.addAttribute("assignment", a);
        model.addAttribute("submissions", submissionRepo.findByAssignmentId(assignmentId));
        model.addAttribute("active", "assignments");
        model.addAttribute("username", auth.getName());
        return "faculty_submissions";
    }

    // Faculty: grade submission
    @PostMapping("/faculty/submissions/{id}/grade")
    public String grade(Authentication auth, @PathVariable Long id, @RequestParam Integer score, @RequestParam(required = false) String feedback) {
        Submission s = submissionRepo.findById(id).orElseThrow();
        s.setScore(score);
        s.setFeedback(feedback);
        submissionRepo.save(s);
        return "redirect:/faculty/assignments/" + s.getAssignment().getId() + "/submissions";
    }

    // Download submitted file
    // Download submitted file
    @GetMapping("/uploads/{filename:.+}")
    public ResponseEntity<Resource> download(@PathVariable String filename) throws MalformedURLException {
        Path path = storage.resolve(filename);
        Resource resource = new UrlResource(path.toUri());

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }
}