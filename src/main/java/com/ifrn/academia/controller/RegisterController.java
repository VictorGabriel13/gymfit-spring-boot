package com.ifrn.academia.controller;

import com.ifrn.academia.Service.UserService;
import com.ifrn.academia.dto.RegisterRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/api/user")
public class RegisterController {

    private final UserService userService;

    public RegisterController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("form", new RegisterRequest());
        return "cadastro";
    }

    @PostMapping("/register")
    public String register(@ModelAttribute("form") RegisterRequest form, Model model) {
        try {
            userService.register(form);
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "cadastro";   // volta pra tela com os campos preenchidos
        }
        return "redirect:/api/user/login?registered";
    }
}