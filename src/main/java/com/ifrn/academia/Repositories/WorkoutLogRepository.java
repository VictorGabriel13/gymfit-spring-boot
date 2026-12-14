package com.ifrn.academia.Repositories;

import com.ifrn.academia.Models.WorkoutLogModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WorkoutLogRepository extends JpaRepository<WorkoutLogModel, Long> {
    List<WorkoutLogModel> findByStudentEmailOrderByCompletedAtDesc(String email);
    List<WorkoutLogModel> findByWorkoutTrainerUserEmailOrderByCompletedAtDesc(String email);
}