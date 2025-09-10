package com.example.lms.service;

import com.example.lms.model.Course;

import java.util.List;
import java.util.Optional;

public interface CourseService {
    Course createCourse(Course course);

    List<Course> findCoursesForStudent(Long studentId);

    List<Course> findCoursesByInstructor(Long instructorId);

    List<Course> findAll();

    Optional<Course> findById(Long id);

    // enroll/unenroll methods from earlier (if you added them)
    boolean enrollStudent(Long courseId, Long studentId);
    boolean unenrollStudent(Long courseId, Long studentId);
    boolean isStudentEnrolled(Long courseId, Long studentId);
}
