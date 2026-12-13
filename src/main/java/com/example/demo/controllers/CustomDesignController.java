
package com.example.demo.controllers;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.models.Customer;
import com.example.demo.models.CustomDesign;
import com.example.demo.services.CustomerRepository;
import com.example.demo.services.CustomDesignRepository;

import jakarta.servlet.http.HttpSession;

@Controller
public class CustomDesignController {

    private final CustomerRepository customerRepository;
    private final CustomDesignRepository customDesignRepository;

    public CustomDesignController(
            CustomerRepository customerRepository,
            CustomDesignRepository customDesignRepository) {

        this.customerRepository = customerRepository;
        this.customDesignRepository = customDesignRepository;
    }

    // CUSTOMER CUSTOM DESIGN PAGE
    @GetMapping("/customer/custom-design")
    public String customDesignPage(HttpSession session, Model model) {

        Integer customerId = (Integer) session.getAttribute("customerId");

        if (customerId == null) {
            return "redirect:/customer/login";
        }

        Customer customer = customerRepository.findById(customerId).orElse(null);

        if (customer == null) {
            session.invalidate();
            return "redirect:/customer/login";
        }

        model.addAttribute("customer", customer);

        // Logged-in customer oda requests mattum display aagum
        model.addAttribute("designRequests",
                customDesignRepository.findByCustomerIdOrderByCreatedAtDesc(customerId));

        return "customer/custom-design";
    }


    // SUBMIT CUSTOM DESIGN REQUEST
    @PostMapping("/customer/custom-design")
    public String submitCustomDesign(

            @RequestParam("jewelleryType") String jewelleryType,
            @RequestParam("material") String material,
            @RequestParam("budget") String budget,
            @RequestParam("description") String description,
            @RequestParam(value = "designImage", required = false) MultipartFile designImage,

            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Integer customerId = (Integer) session.getAttribute("customerId");

        if (customerId == null) {
            return "redirect:/customer/login";
        }

        Customer customer = customerRepository.findById(customerId).orElse(null);

        if (customer == null) {
            session.invalidate();
            return "redirect:/customer/login";
        }

        if (jewelleryType.isBlank() || material.isBlank()
                || budget.isBlank() || description.isBlank()) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage", "Please fill all required fields.");

            return "redirect:/customer/custom-design";
        }

        String imageFileName = null;

        try {

            if (designImage != null && !designImage.isEmpty()) {

                String originalName = designImage.getOriginalFilename();

                String extension = "";

                if (originalName != null && originalName.contains(".")) {
                    extension = originalName.substring(
                            originalName.lastIndexOf(".")).toLowerCase();
                }

                if (!extension.matches("\\.(jpg|jpeg|png|webp)")) {
                    redirectAttributes.addFlashAttribute(
                            "errorMessage", "Only JPG, JPEG, PNG and WEBP images are allowed.");

                    return "redirect:/customer/custom-design";
                }

                if (designImage.getSize() > 5 * 1024 * 1024) {
                    redirectAttributes.addFlashAttribute(
                            "errorMessage", "Image size must be below 5 MB.");

                    return "redirect:/customer/custom-design";
                }

                imageFileName = UUID.randomUUID() + extension;

                Path uploadPath = Paths.get(
                        "src/main/resources/static/uploads/custom-designs");

                Files.createDirectories(uploadPath);

                Files.copy(
                        designImage.getInputStream(),
                        uploadPath.resolve(imageFileName));
            }

            CustomDesign design = new CustomDesign();

            design.setCustomerId(customerId);
            design.setCustomerName(customer.getName());
            design.setCustomerEmail(customer.getEmail());
            design.setJewelleryType(jewelleryType);
            design.setMaterial(material);
            design.setBudget(budget);
            design.setDescription(description);
            design.setImageFileName(imageFileName);
            design.setStatus("PENDING");

            customDesignRepository.save(design);

            redirectAttributes.addFlashAttribute(
                    "successMessage", "Your custom design request submitted successfully!");

        } catch (IOException e) {

            e.printStackTrace();

            redirectAttributes.addFlashAttribute(
                    "errorMessage", "Image upload failed. Please try again.");

        }

        return "redirect:/customer/custom-design";
    }
}
