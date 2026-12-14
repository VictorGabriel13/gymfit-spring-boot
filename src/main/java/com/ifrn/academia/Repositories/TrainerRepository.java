package com.ifrn.academia.Repositories;

import com.ifrn.academia.Models.TrainerModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TrainerRepository extends JpaRepository<TrainerModel, Long> {
    Optional<TrainerModel> findByUserEmail(String email);
}