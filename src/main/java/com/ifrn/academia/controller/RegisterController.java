package com.ifrn.academia.controller;

import org.springframework.ui.Model;
import com.ifrn.academia.Models.UserModel;
import com.ifrn.academia.Service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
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
    public String registerController() {
        return "cadastro";
    }

    //Método para salvar os dados do User no banco de dados
    @PostMapping("/register")
    public String save(UserModel newUser, Model model) {
        try {
            userService.cadastrar(newUser);
            return "redirect:/login";

        } catch (IllegalArgumentException e) {
            model.addAttribute("erro", e.getMessage());
            return "cadastro";
        }

    }
}
