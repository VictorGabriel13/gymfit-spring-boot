package com.ifrn.academia.controller;

import com.ifrn.academia.Models.UserModel;
import com.ifrn.academia.Repositories.*;
import com.ifrn.academia.dto.ProfileRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/api/user/profile")
public class ProfileController {

    private final UserRepository userRepository;
    private final SubscriptionRepository subscriptionRepository;
    private OrderRepository orderRepository;
    private final TrainerRepository trainerRepository;
    private final WorkoutRepository workoutRepository;
    private final WorkoutLogRepository logRepository;
    private final ClassBookingRepository bookingRepository;

    public ProfileController(UserRepository userRepository, SubscriptionRepository subscriptionRepository,OrderRepository orderRepository,TrainerRepository trainerRepository, WorkoutRepository workoutRepository, WorkoutLogRepository logRepository, ClassBookingRepository bookingRepository) {
        this.userRepository = userRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.orderRepository = orderRepository;
        this.trainerRepository = trainerRepository;
        this.workoutRepository = workoutRepository;
        this.logRepository = logRepository;
        this.bookingRepository = bookingRepository;
    }

    @GetMapping
    public String show(Principal principal, Model model) {
        model.addAttribute("user", userRepository.findByEmail(principal.getName()).orElseThrow());
        model.addAttribute("subscription", subscriptionRepository
                .findFirstByUserEmailOrderByIdDesc(principal.getName()).orElse(null));
        model.addAttribute("orders", orderRepository.findByUserEmailOrderByIdDesc(principal.getName()));
        model.addAttribute("trainer", trainerRepository.findByUserEmail(principal.getName()).orElse(null));

        model.addAttribute("workouts", workoutRepository.findByStudentEmailOrderByIdDesc(principal.getName()));

        model.addAttribute("logs", logRepository.findByStudentEmailOrderByCompletedAtDesc(principal.getName()));

        model.addAttribute("bookings", bookingRepository.findByStudentEmailOrderByScheduledAtDesc(principal.getName()));

        return "profile";
    }

    @PostMapping
    public String update(ProfileRequest request, Principal principal, RedirectAttributes redirect) {
        String name = request.name() == null ? "" : request.name().trim();
        String phone = request.telephone() == null ? "" : request.telephone().replaceAll("\\D", "");

        if (name.length() < 5 || phone.length() < 10 || phone.length() > 11 || request.goal() == null) {
            redirect.addFlashAttribute("error", "Confira o nome, o celular com DDD e o objetivo.");
            return "redirect:/api/user/profile";
        }

        // só estes três campos mudam: e-mail, CPF e perfil de acesso ficam intactos
        UserModel user = userRepository.findByEmail(principal.getName()).orElseThrow();
        user.setName(name);
        user.setTelephone(phone);
        user.setGoal(request.goal());
        userRepository.save(user);

        redirect.addFlashAttribute("success", "Perfil atualizado!");
        return "redirect:/api/user/profile";
    }
}