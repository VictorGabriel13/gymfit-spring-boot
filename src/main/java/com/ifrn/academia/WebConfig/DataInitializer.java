package com.ifrn.academia.WebConfig;

import com.ifrn.academia.Models.*;
import com.ifrn.academia.Repositories.*;
import com.ifrn.academia.entities.Goal;
import com.ifrn.academia.entities.ProductType;
import com.ifrn.academia.entities.RoleUser;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final PlanRepository plans;
    private final UserRepository users;
    private final ProductRepository products;
    private final TrainerRepository trainers;
    private final ExerciseRepository exercises;
    private final PasswordEncoder encoder;
    private final String adminPassword;

    @Value("${app.trainer.natanael.password}")
    private String natanaelPassword;

    @Value("${app.trainer.sara.password}")
    private String saraPassword;

    @Value("${app.trainer.lenilson.password}")
    private String lenilsonPassword;

    public DataInitializer(PlanRepository plans, UserRepository users, ProductRepository products, ExerciseRepository exercises,
                           TrainerRepository trainers, PasswordEncoder encoder,
                           @Value("${app.admin.password}") String adminPassword) {
        this.plans = plans;
        this.users = users;
        this.products = products;
        this.trainers = trainers;
        this.exercises = exercises;
        this.encoder = encoder;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(String... args) {
        if (plans.count() == 0) {
            savePlan("Básico", "Acesso à musculação;Horário comercial;Avaliação física inicial", "79.00");
            savePlan("Plus", "Acesso livre 6h–23h;Aulas coletivas;Treino montado por instrutor", "119.00");
            savePlan("Premium", "Acesso 24h em todas as unidades;2 sessões mensais com personal;Acompanhamento nutricional", "189.00");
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

        if (products.count() == 0) {
            saveProduct("Whey Protein 900g", "129.90", ProductType.SUPPLEMENT);
            saveProduct("Creatina 300g", "89.90", ProductType.SUPPLEMENT);
            saveProduct("Pré-treino 300g", "99.90", ProductType.SUPPLEMENT);
            saveProduct("Camiseta Dry Fit", "59.90", ProductType.CLOTHING);
            saveProduct("Shorts de Treino", "69.90", ProductType.CLOTHING);
            saveProduct("Garrafa 1L", "39.90", ProductType.ACCESSORY);
            saveProduct("Luvas de Treino", "49.90", ProductType.ACCESSORY);
            saveProduct("Faixa Elástica", "29.90", ProductType.ACCESSORY);
        }

        // troca os personais antigos sem perder treinos e aulas (só age na primeira vez)
        updateTrainer("rafael@gymfit.com", "Natanael Barbosa", "natanael.barbosa@gmail.com", natanaelPassword);
        updateTrainer("camila@gymfit.com", "Sara Forte", "sara.forte@gmail.com", saraPassword);
        updateTrainer("thiago@gymfit.com", "Lenilson Barbosa", "lenilson.barbosa@gmail.com", lenilsonPassword);

        saveTrainer("Natanael Barbosa", "natanael.barbosa@gmail.com", "00000000001", "Hipertrofia e força", 8, natanaelPassword);
        saveTrainer("Sara Forte", "sara.forte@gmail.com", "00000000002", "Emagrecimento e funcional", 6, saraPassword);
        saveTrainer("Lenilson Barbosa", "lenilson.barbosa@gmail.com", "00000000003", "Reabilitação e mobilidade", 10, lenilsonPassword);

        if (exercises.count() == 0) {
            for (String name : List.of("Supino reto", "Supino inclinado", "Tríceps na polia", "Puxada frontal",
                    "Remada curvada", "Rosca direta", "Agachamento", "Leg press", "Cadeira extensora",
                    "Desenvolvimento", "Elevação lateral", "Abdominal")) {
                ExerciseModel exercise = new ExerciseModel();
                exercise.setName(name);
                exercises.save(exercise);
            }
        }
    }

    private void updateTrainer(String oldEmail, String name, String email, String password) {
        if (users.existsByEmail(email)) return;

        users.findByEmail(oldEmail).ifPresent(user -> {
            user.setName(name);
            user.setEmail(email);
            user.setPassword(encoder.encode(password));
            users.save(user);
        });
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

    private void saveProduct(String name, String price, ProductType type) {
        ProductModel product = new ProductModel();
        product.setName(name);
        product.setPrice(new BigDecimal(price));
        product.setType(type);
        product.setStock(20);
        products.save(product);
    }

    private void saveTrainer(String name, String email, String cpf, String specialty, int years, String password) {
        if (users.existsByEmail(email)) return;

        UserModel user = new UserModel();
        user.setName(name);
        user.setEmail(email);
        user.setCpf(cpf);
        user.setTelephone("00000000000");
        user.setDateOfBirth(LocalDate.of(1995, 1, 1));
        user.setGoal(Goal.CONDITIONING);
        user.setRole(RoleUser.TRAINER);
        user.setPassword(encoder.encode(password));
        users.save(user);

        TrainerModel trainer = new TrainerModel();
        trainer.setUser(user);
        trainer.setSpecialty(specialty);
        trainer.setYearsOfExperience(years);
        trainers.save(trainer);
    }
}