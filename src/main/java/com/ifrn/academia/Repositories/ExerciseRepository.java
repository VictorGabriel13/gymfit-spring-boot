package com.ifrn.academia.Repositories;

import com.ifrn.academia.Models.ExerciseModel;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExerciseRepository extends JpaRepository<ExerciseModel, Long> {
}