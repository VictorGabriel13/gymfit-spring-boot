package com.ifrn.academia.Repositories;

import com.ifrn.academia.Models.WorkoutModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WorkoutRepository extends JpaRepository<WorkoutModel, Long> {
    List<WorkoutModel> findByTrainerUserEmailOrderByIdDesc(String email);
    List<WorkoutModel> findByStudentEmailOrderByIdDesc(String email);boolean existsByTrainerUserId(Long userId);

}