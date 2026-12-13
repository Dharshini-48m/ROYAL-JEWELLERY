
package com.example.demo.controllers;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.demo.models.Customer;
import com.example.demo.services.CustomerRepository;

@Controller
public class CustomerAccountController {

    private final CustomerRepository customerRepository;

    public CustomerAccountController(
            CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    // Customer Account Page
    @GetMapping("/customer/account")
    public String showAccount(
            HttpSession session,
            Model model) {

        Integer customerId =
                (Integer) session.getAttribute("customerId");

        if (customerId == null) {
            return "redirect:/customer/login";
        }

        Customer customer =
                customerRepository.findById(customerId).orElse(null);

        if (customer == null) {
            session.invalidate();
            return "redirect:/customer/login";
        }

        model.addAttribute("customer", customer);

        return "customer/account";
    }
}
