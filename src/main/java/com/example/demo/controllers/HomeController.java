
package com.example.demo.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.data.domain.Sort;

import com.example.demo.services.ProductsRepository;

@Controller
public class HomeController {

    private final ProductsRepository repo;

    public HomeController(ProductsRepository repo) {
        this.repo = repo;
    }

    // HOME PAGE
    @GetMapping("/")
    public String home(Model model) {

        model.addAttribute("products",
            repo.findAll(Sort.by(Sort.Direction.DESC, "id")));

        return "home";
    }

    // ABOUT US PAGE
    @GetMapping("/about")
    public String about() {

        return "about";
    }

    // CONTACT US PAGE
    @GetMapping("/contact")
    public String contact() {

        return "contact";
    }

}
