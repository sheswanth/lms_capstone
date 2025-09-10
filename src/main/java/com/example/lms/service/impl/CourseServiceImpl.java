package com.example.lms.service.impl;

import com.example.lms.model.Course;
import com.example.lms.model.User;
import com.example.lms.repository.CourseRepository;
import com.example.lms.repository.UserRepository;
import com.example.lms.service.CourseService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Transactional
public class CourseServiceImpl implements CourseService {

    private final CourseRepository courseRepository;
    private final UserRepository userRepository;

    public CourseServiceImpl(CourseRepository courseRepository,
                             UserRepository userRepository) {
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
    }

    @Override
    public Course createCourse(Course course) {
        return courseRepository.save(course);
    }

    @Override
    public List<Course> findCoursesForStudent(Long studentId) {
        try {
            return courseRepository.findByStudents_Id(studentId);
        } catch (Exception ex) {
            return Collections.emptyList();
        }
    }

    @Override
    public List<Course> findCoursesByInstructor(Long instructorId) {
        try {
            Optional<User> u = userRepository.findById(instructorId);
            if (u.isPresent()) {
                return courseRepository.findByInstructorEmail(u.get().getEmail());
            }
        } catch (Exception ignored) {}
        return Collections.emptyList();
    }

    @Override
    public List<Course> findAll() {
        return courseRepository.findAll();
    }

    @Override
    public Optional<Course> findById(Long id) {
        return courseRepository.findById(id);
    }

    @Override
    public boolean enrollStudent(Long courseId, Long studentId) {
        Optional<Course> oc = courseRepository.findById(courseId);
        Optional<User> ou = userRepository.findById(studentId);
        if (oc.isEmpty() || ou.isEmpty()) return false;

        Course course = oc.get();
        User student = ou.get();

        Set<User> students = course.getStudents();
        if (students == null) {
            students = new HashSet<>();
            course.setStudents(students);
        }
        boolean added = students.add(student);
        if (added) {
            courseRepository.save(course);
        }
        return added;
    }

    @Override
    public boolean unenrollStudent(Long courseId, Long studentId) {
        Optional<Course> oc = courseRepository.findById(courseId);
        Optional<User> ou = userRepository.findById(studentId);
        if (oc.isEmpty() || ou.isEmpty()) return false;

        Course course = oc.get();
        User student = ou.get();

        Set<User> students = course.getStudents();
        if (students == null) return false;
        boolean removed = students.remove(student);
        if (removed) {
            courseRepository.save(course);
        }
        return removed;
    }

    @Override
    public boolean isStudentEnrolled(Long courseId, Long studentId) {
        Optional<Course> oc = courseRepository.findById(courseId);
        if (oc.isEmpty()) return false;
        Course course = oc.get();
        return course.getStudents() != null && course.getStudents().stream().anyMatch(u -> Objects.equals(u.getId(), studentId));
    }
}
