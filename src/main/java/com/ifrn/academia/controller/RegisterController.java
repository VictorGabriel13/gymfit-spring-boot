package com.ifrn.academia.controller;

import com.ifrn.academia.Models.PlanModel;
import com.ifrn.academia.Repositories.PlanRepository;
import com.ifrn.academia.Service.UserService;
import com.ifrn.academia.dto.RegisterRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/api/user")
public class RegisterController {

    private final UserService userService;
    private final PlanRepository planRepository;

    public RegisterController(UserService userService, PlanRepository planRepository) {
        this.userService = userService;
        this.planRepository = planRepository;
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("form", new RegisterRequest());
        return "cadastro";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") RegisterRequest form,
                           BindingResult result,
                           Model model) {
        if (result.hasErrors()) {
            var erro = result.getFieldErrors().get(0);
            model.addAttribute("error", erro.isBindingFailure() ? "Confira os dados." : erro.getDefaultMessage());
            return "cadastro";
        }
        try {
            userService.register(form);
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "cadastro";   // volta pra tela com os campos preenchidos
        }
        return "redirect:/api/user/login?registered";
    }

    @ModelAttribute("plans")
    public List<PlanModel> plans() {
        return planRepository.findAll(Sort.by("price"));
    }
}