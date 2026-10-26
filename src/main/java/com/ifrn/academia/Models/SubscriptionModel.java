package com.ifrn.academia.Models;

import com.ifrn.academia.entities.SubscriptionStatus;
import jakarta.persistence.*;
import org.springframework.data.annotation.Id;

import java.time.LocalDate;

public class SubscriptionModel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate startDate;
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    private SubscriptionStatus status;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private UserModel user;

    @ManyToOne
    @JoinColumn(name = "plan_id", nullable = false)
    private PlanModel plan;
}
