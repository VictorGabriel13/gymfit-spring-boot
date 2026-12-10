package com.ifrn.academia.controller;

import com.ifrn.academia.Models.PlanModel;
import com.ifrn.academia.Repositories.PlanRepository;
import com.ifrn.academia.Service.UserService;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;

@Controller
public class HomeController {

    private final PlanRepository planRepository;
    public HomeController(PlanRepository planRepository) {
        this.planRepository = planRepository;
    }

    @GetMapping("/")
    public String redirectHome() {
        return "redirect:/home";
    }

    @GetMapping("/home")
    public String homeController() {
        return "home";
    }
    @GetMapping("/user/profile")
    public String profile() {
        return "profile";
    }

    @GetMapping("/user/finalizar/pedido")
    public String finalizar() {
        return "finalizar-pedido";
    }

    @ModelAttribute("plans")
    public List<PlanModel> plans() {
        return planRepository.findAll(Sort.by("price"));
    }
}
