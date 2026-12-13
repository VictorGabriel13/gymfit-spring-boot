package com.ifrn.academia.Repositories;

import com.ifrn.academia.Models.ClassBookingModel;
import com.ifrn.academia.entities.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface ClassBookingRepository extends JpaRepository<ClassBookingModel, Long> {
    List<ClassBookingModel> findByStudentEmailOrderByScheduledAtDesc(String email);
    List<ClassBookingModel> findByTrainerUserEmailOrderByScheduledAtAsc(String email);
    boolean existsByTrainerIdAndScheduledAtAndStatus(Long trainerId, LocalDateTime scheduledAt, BookingStatus status);
    long countByTrainerIdAndStatusAndScheduledAtBefore(Long trainerId, BookingStatus status, LocalDateTime date);
    long countByTrainerIdAndStatusAndScheduledAtAfter(Long trainerId, BookingStatus status, LocalDateTime date);
}