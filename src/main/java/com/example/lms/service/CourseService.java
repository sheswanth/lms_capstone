package com.example.lms.service;

import com.example.lms.model.Course;
import com.example.lms.model.User;
import java.util.List;
import java.util.Optional;

public interface CourseService {

    List<Course> findAll();

    Optional<Course> findById(Long id);

    List<Course> findCoursesForStudent(User student);

    List<Course> findCoursesByInstructor(User instructor);

    Course createCourse(Course course, User instructor);

    boolean enrollStudent(Long courseId, Long studentId);

    boolean unenrollStudent(Long courseId, Long studentId);
}
