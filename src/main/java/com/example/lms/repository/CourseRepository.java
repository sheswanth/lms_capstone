package com.example.lms.repository;

import com.example.lms.model.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CourseRepository extends JpaRepository<Course, Long> {
    List<Course> findByInstructorEmail(String instructorEmail);
    List<Course> findByStudents_Id(Long studentId);
    Optional<Course> findById(Long id);
}
