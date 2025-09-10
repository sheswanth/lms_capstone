package com.example.lms.model;

import javax.persistence.*;

@Entity
@Table(name = "assignments")
public class Assignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    @Column(length = 2000)
    private String description;

    @ManyToOne
    @JoinColumn(name = "course_id")
    private Course course;

    public Assignment() {}

    public Assignment(String title, String description, Course course) {
        this.title = title;
        this.description = description;
        this.course = course;
    }

    // --- Getters & Setters ---
    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }

    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }

    public void setDescription(String description) { this.description = description; }

    public Course getCourse() { return course; }

    public void setCourse(Course course) { this.course = course; }
}
