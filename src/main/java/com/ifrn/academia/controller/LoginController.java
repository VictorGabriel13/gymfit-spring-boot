package com.ifrn.academia.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/api/user")
public class LoginController {

    @GetMapping("/login")
    public String loginController() {
        return "login";
    }

}
