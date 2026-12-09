package com.ifrn.academia.Models;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
public class WorkoutLogModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "student_id", nullable = false)
    private UserModel student;

    @ManyToOne
    @JoinColumn(name = "workout_id", nullable = false)
    private WorkoutModel workout;

    @Column(nullable = false)
    private LocalDateTime completedAt = LocalDateTime.now();

    @Column(length = 500)
    private String notes;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public UserModel getStudent() {
        return student;
    }

    public void setStudent(UserModel student) {
        this.student = student;
    }

    public WorkoutModel getWorkout() {
        return workout;
    }

    public void setWorkout(WorkoutModel workout) {
        this.workout = workout;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}