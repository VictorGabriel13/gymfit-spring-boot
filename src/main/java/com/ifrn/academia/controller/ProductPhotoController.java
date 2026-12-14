package com.ifrn.academia.controller;

import com.ifrn.academia.Models.ProductModel;
import com.ifrn.academia.Repositories.ProductRepository;
import com.ifrn.academia.Service.PhotoStorageService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;

@Controller
public class ProductPhotoController {

    private final ProductRepository productRepository;
    private final PhotoStorageService storage;

    public ProductPhotoController(ProductRepository productRepository, PhotoStorageService storage) {
        this.productRepository = productRepository;
        this.storage = storage;
    }

    @PostMapping("/api/admin/products/{id}/photo")
    public String upload(@PathVariable Long id,
                         @RequestParam("photo") MultipartFile photo,
                         RedirectAttributes redirect) throws IOException {
        ProductModel product = productRepository.findById(id).orElseThrow();
        try {
            String oldPath = product.getImagePath();
            product.setImagePath(storage.save(photo));
            productRepository.save(product);
            storage.delete(oldPath);
            redirect.addFlashAttribute("message", "Foto do produto atualizada!");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("message", e.getMessage());
        }
        return "redirect:/api/admin";
    }
}