package com.ifrn.academia.controller;

import com.ifrn.academia.Models.UserModel;
import com.ifrn.academia.Repositories.UserRepository;
import com.ifrn.academia.Service.PhotoStorageService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.security.Principal;

@Controller
public class PhotoController {

    private final UserRepository userRepository;
    private final PhotoStorageService storage;

    public PhotoController(UserRepository userRepository, PhotoStorageService storage) {
        this.userRepository = userRepository;
        this.storage = storage;
    }

    @PostMapping("/api/user/profile/photo")
    public String upload(@RequestParam("photo") MultipartFile photo,
                         Principal principal,
                         RedirectAttributes redirect) throws IOException {
        UserModel user = userRepository.findByEmail(principal.getName()).orElseThrow();
        try {
            String oldPath = user.getPhotoPath();
            user.setPhotoPath(storage.save(photo));
            userRepository.save(user);
            storage.delete(oldPath);
            redirect.addFlashAttribute("photoSuccess", "Foto atualizada!");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("photoError", e.getMessage());
        }
        return "redirect:/api/user/profile";
    }
}