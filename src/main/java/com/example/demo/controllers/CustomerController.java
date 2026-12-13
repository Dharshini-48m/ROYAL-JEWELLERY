
package com.example.demo.controllers;

import java.util.Locale;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.models.Customer;
import com.example.demo.services.CustomerRepository;
import com.example.demo.services.PasswordUtil;

@Controller
public class CustomerController {

    private final CustomerRepository customerRepository;
    private final PasswordUtil passwordUtil;

    public CustomerController(
            CustomerRepository customerRepository,
            PasswordUtil passwordUtil) {
        this.customerRepository = customerRepository;
        this.passwordUtil = passwordUtil;
    }

    // Registration Page
    @GetMapping("/customer/register")
    public String showRegisterPage() {
        return "customer/register";
    }

    // Save Customer
    @PostMapping("/customer/register")
    public String registerCustomer(
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam(defaultValue = "") String phone,
            @RequestParam String password,
            @RequestParam String confirmPassword,
            Model model,
            RedirectAttributes redirectAttributes) {

        email = email.trim().toLowerCase(Locale.ROOT);

        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            model.addAttribute("error",
                    "Please fill all required fields.");
            return "customer/register";
        }

        if (!password.equals(confirmPassword)) {
            model.addAttribute("error",
                    "Passwords do not match.");
            return "customer/register";
        }

        if (password.length() < 8) {
            model.addAttribute("error",
                    "Password must contain at least 8 characters.");
            return "customer/register";
        }

        if (customerRepository.existsByEmail(email)) {
            model.addAttribute("error",
                    "This email is already registered.");
            return "customer/register";
        }

        Customer customer = new Customer();
        customer.setName(name.trim());
        customer.setEmail(email);
        customer.setPhone(phone.trim());
        customer.setPasswordHash(
                passwordUtil.hashPassword(password));

        customerRepository.save(customer);

        redirectAttributes.addFlashAttribute(
                "success",
                "Registration successful! Please login.");

        return "redirect:/customer/login";
    }

    // Login Page
    @GetMapping("/customer/login")
    public String showLoginPage() {
        return "customer/login";
    }

    // Customer Login
    @PostMapping("/customer/login")
    public String loginCustomer(
            @RequestParam String email,
            @RequestParam String password,
            HttpSession session,
            Model model) {

        email = email.trim().toLowerCase(Locale.ROOT);

        Customer customer = customerRepository.findByEmail(email);

        if (customer == null ||
                !passwordUtil.verifyPassword(
                        password, customer.getPasswordHash())) {

            model.addAttribute("error",
                    "Invalid email address or password.");

            return "customer/login";
        }

        session.setAttribute("customerId", customer.getId());
        session.setAttribute("customerName", customer.getName());
        session.setAttribute("customerEmail", customer.getEmail());

        return "redirect:/customer/account";
    }

    // Customer Logout
    @GetMapping("/customer/logout")
    public String logoutCustomer(HttpSession session) {
        session.invalidate();
        return "redirect:/customer/login";
    }
}
