package com.example.lms.model;

import javax.persistence.*;
import java.util.*;

@Entity
@Table(name = "courses")
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    @Column(length = 2000)
    private String description;

    /**
     * Simple string reference to the instructor (email).
     * You can change this to a relationship to User if you prefer.
     */
    @Column(name = "instructor_email")
    private String instructorEmail;

    /**
     * Many-to-many: students enrolled in this course.
     * This uses a join table course_students(course_id, student_id)
     * Assumes User entity exists in com.example.lms.model.User with field id.
     */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "course_students",
            joinColumns = @JoinColumn(name = "course_id"),
            inverseJoinColumns = @JoinColumn(name = "student_id"))
    private Set<User> students = new HashSet<>();

    // -------- constructors --------
    public Course() {}

    public Course(String title, String description, String instructorEmail) {
        this.title = title;
        this.description = description;
        this.instructorEmail = instructorEmail;
    }

    // -------- getters / setters --------
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getInstructorEmail() { return instructorEmail; }
    public void setInstructorEmail(String instructorEmail) { this.instructorEmail = instructorEmail; }

    public Set<User> getStudents() { return students; }
    public void setStudents(Set<User> students) { this.students = students; }

    // convenience
    public void addStudent(User u) { this.students.add(u); }
    public void removeStudent(User u) { this.students.remove(u); }
}
