package com.example.lms.repository;

import com.example.lms.model.Assignment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
    // ✅ Query method: Spring will generate this automatically
    List<Assignment> findByCourse_Id(Long courseId);

    java.util.List<Assignment> findByCourseId(Long courseId);
    java.util.List<Assignment> findByCourseIn(java.util.Collection<com.example.lms.model.Course> courses);
}

