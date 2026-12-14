package com.ifrn.academia.Repositories;

import com.ifrn.academia.Models.SubscriptionModel;
import com.ifrn.academia.entities.SubscriptionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SubscriptionRepository extends JpaRepository<SubscriptionModel, Long> {

    Optional<SubscriptionModel> findFirstByUserEmailOrderByIdDesc(String email);

    List<SubscriptionModel> findByStatusOrderByIdDesc(SubscriptionStatus status);
}