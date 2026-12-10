package com.ifrn.academia.Repositories;

import com.ifrn.academia.Models.PlanModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PlanRepository extends JpaRepository<PlanModel, Long> {

    Optional<PlanModel> findByName(String name);
}