package com.ifrn.academia.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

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
}
