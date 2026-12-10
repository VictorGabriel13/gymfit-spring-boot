package com.ifrn.academia.WebConfig;

import com.ifrn.academia.Models.PlanModel;
import com.ifrn.academia.Models.UserModel;
import com.ifrn.academia.Repositories.PlanRepository;
import com.ifrn.academia.Repositories.UserRepository;
import com.ifrn.academia.entities.Goal;
import com.ifrn.academia.entities.RoleUser;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;

@Component
public class DataInitializer implements CommandLineRunner {

    private final PlanRepository plans;
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final String adminPassword;

    public DataInitializer(PlanRepository plans, UserRepository users, PasswordEncoder encoder,
                           @Value("${app.admin.password}") String adminPassword) {
        this.plans = plans;
        this.users = users;
        this.encoder = encoder;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(String... args) {
        if (plans.count() == 0) {
            savePlan("Básico", "Acesso à musculação", "79.00");
            savePlan("Plus", "Musculação e aulas coletivas", "119.00");
            savePlan("Premium", "Acesso completo com personal", "189.00");
        }

        if (!users.existsByEmail("admin@gymfit.com")) {
            UserModel admin = new UserModel();
            admin.setName("Administrador");
            admin.setEmail("admin@gymfit.com");
            admin.setCpf("00000000000");
            admin.setTelephone("00000000000");
            admin.setDateOfBirth(LocalDate.of(2000, 1, 1));
            admin.setGoal(Goal.CONDITIONING);
            admin.setRole(RoleUser.ADMIN);
            admin.setPassword(encoder.encode(adminPassword));
            users.save(admin);
        }
    }

    private void savePlan(String name, String description, String price) {
        PlanModel plan = new PlanModel();
        plan.setName(name);
        plan.setDescription(description);
        plan.setPrice(new BigDecimal(price));
        plan.setPlanduration(Duration.ofDays(30));
        plan.setActive(true);
        plans.save(plan);
    }
}