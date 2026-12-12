package com.ifrn.academia.Models;

import com.ifrn.academia.entities.BookingStatus;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
public class ClassBookingModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "student_id", nullable = false)
    private UserModel student;

    @ManyToOne
    @JoinColumn(name = "trainer_id", nullable = false)
    private TrainerModel trainer;

    @Column(nullable = false)
    private LocalDateTime scheduledAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookingStatus status = BookingStatus.PENDING;

    public Long getId() { return id; }
    public UserModel getStudent() { return student; }
    public void setStudent(UserModel student) { this.student = student; }
    public TrainerModel getTrainer() { return trainer; }
    public void setTrainer(TrainerModel trainer) { this.trainer = trainer; }
    public LocalDateTime getScheduledAt() { return scheduledAt; }
    public void setScheduledAt(LocalDateTime scheduledAt) { this.scheduledAt = scheduledAt; }
    public BookingStatus getStatus() { return status; }
    public void setStatus(BookingStatus status) { this.status = status; }
}