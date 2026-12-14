package com.ifrn.academia.controller;

import com.ifrn.academia.Models.PlanModel;
import com.ifrn.academia.Models.ProductModel;
import com.ifrn.academia.Models.TrainerModel;
import com.ifrn.academia.Repositories.PlanRepository;
import com.ifrn.academia.Repositories.ProductRepository;
import com.ifrn.academia.Repositories.TrainerRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;

@Controller
public class HomeController {

    private final PlanRepository planRepository;
    private final ProductRepository productRepository;
    private final TrainerRepository trainerRepository;

    public HomeController(PlanRepository planRepository,ProductRepository productRepository, TrainerRepository trainerRepository) {
        this.planRepository = planRepository;
        this.productRepository = productRepository;
        this.trainerRepository = trainerRepository;
    }

    @GetMapping("/")
    public String redirectHome() {
        return "redirect:/home";
    }

    @GetMapping("/home")
    public String homeController() {
        return "home";
    }
    @ModelAttribute("plans")
    public List<PlanModel> plans() {
        return planRepository.findAll(Sort.by("price"));
    }

    @ModelAttribute("products")
    public List<ProductModel> products() {
        return productRepository.findByActiveTrueOrderById();
    }

    @ModelAttribute("trainers")
    public List<TrainerModel> trainers() {
        return trainerRepository.findAll();
    }

}
