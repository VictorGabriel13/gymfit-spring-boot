package com.ifrn.academia.controller;

import com.ifrn.academia.Models.SubscriptionModel;
import com.ifrn.academia.Repositories.PlanRepository;
import com.ifrn.academia.Repositories.SubscriptionRepository;
import com.ifrn.academia.Repositories.UserRepository;
import com.ifrn.academia.entities.SubscriptionStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDate;

@Controller
public class SubscriptionController {

    private final SubscriptionRepository subscriptions;
    private final PlanRepository plans;
    private final UserRepository users;

    public SubscriptionController(SubscriptionRepository subscriptions, PlanRepository plans, UserRepository users) {
        this.subscriptions = subscriptions;
        this.plans = plans;
        this.users = users;
    }

    @PostMapping("/api/user/subscribe")
    public String subscribe(@RequestParam Long planId, Principal principal, RedirectAttributes redirect) {
        boolean hasPlan = subscriptions.findFirstByUserEmailOrderByIdDesc(principal.getName())
                .map(s -> s.getStatus() == SubscriptionStatus.PENDING || s.getStatus() == SubscriptionStatus.ACTIVE)
                .orElse(false);

        if (hasPlan) {
            redirect.addFlashAttribute("error", "Você já tem um plano ativo ou aguardando pagamento.");
        } else {
            SubscriptionModel subscription = new SubscriptionModel();
            subscription.setUser(users.findByEmail(principal.getName()).orElseThrow());
            subscription.setPlan(plans.findById(planId).orElseThrow());
            subscription.setStartDate(LocalDate.now());
            subscription.setStatus(SubscriptionStatus.PENDING);
            subscriptions.save(subscription);
            redirect.addFlashAttribute("success", "Plano solicitado! Aguarde a confirmação do pagamento.");
        }
        return "redirect:/api/user/profile";
    }
}