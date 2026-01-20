package com.example.lms.service.impl;

import com.example.lms.model.Course;
import com.example.lms.model.User;
import com.example.lms.repository.CourseRepository;
import com.example.lms.repository.UserRepository;
import com.example.lms.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class CourseServiceImpl implements CourseService {

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public List<Course> findAll() {
        return courseRepository.findAll();
    }

    @Override
    public Optional<Course> findById(Long id) {
        return courseRepository.findById(id);
    }

    @Override
    public List<Course> findCoursesForStudent(User student) {
        List<Course> allCourses = courseRepository.findAll();
        List<Course> enrolled = new ArrayList<>();

        for (Course c : allCourses) {
            if (c.getStudents() != null && c.getStudents().contains(student)) {
                enrolled.add(c);
            }
        }
        return enrolled;
    }

    @Override
    public List<Course> findCoursesByInstructor(User instructor) {
        return courseRepository.findByInstructorEmail(instructor.getEmail());
    }

    @Override
    public Course createCourse(Course course, User instructor) {
        course.setInstructorEmail(instructor.getEmail());
        return courseRepository.save(course);
    }

    @Override
    public boolean enrollStudent(Long courseId, Long studentId) {
        Optional<Course> courseOpt = courseRepository.findById(courseId);
        Optional<User> studentOpt = userRepository.findById(studentId);

        if (courseOpt.isPresent() && studentOpt.isPresent()) {
            Course course = courseOpt.get();
            User student = studentOpt.get();

            // ✅ Use HashSet instead of ArrayList
            if (course.getStudents() == null) {
                course.setStudents(new HashSet<>());
            }

            if (!course.getStudents().contains(student)) {
                course.getStudents().add(student);
                courseRepository.save(course);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean unenrollStudent(Long courseId, Long studentId) {
        Optional<Course> courseOpt = courseRepository.findById(courseId);
        Optional<User> studentOpt = userRepository.findById(studentId);

        if (courseOpt.isPresent() && studentOpt.isPresent()) {
            Course course = courseOpt.get();
            User student = studentOpt.get();

            if (course.getStudents() != null && course.getStudents().contains(student)) {
                course.getStudents().remove(student);
                courseRepository.save(course);
                return true;
            }
        }
        return false;
    }
}
