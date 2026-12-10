package com.ifrn.academia.Repositories;

import com.ifrn.academia.Models.SubscriptionModel;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubscriptionRepository extends JpaRepository<SubscriptionModel, Long> {
}