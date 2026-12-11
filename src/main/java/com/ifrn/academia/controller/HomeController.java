package com.ifrn.academia.controller;

import com.ifrn.academia.Models.PlanModel;
import com.ifrn.academia.Models.ProductModel;
import com.ifrn.academia.Repositories.PlanRepository;
import com.ifrn.academia.Repositories.ProductRepository;
import com.ifrn.academia.Service.UserService;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;

@Controller
public class HomeController {

    private final PlanRepository planRepository;
    private final ProductRepository productRepository;
    public HomeController(PlanRepository planRepository,ProductRepository productRepository) {
        this.planRepository = planRepository;
        this.productRepository = productRepository;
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

}
