
package com.example.demo.controllers;

import com.example.demo.models.CustomDesign;
import com.example.demo.services.CustomDesignRepository;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AdminDesignController {

    private final CustomDesignRepository designRepository;

    public AdminDesignController(CustomDesignRepository designRepository) {
        this.designRepository = designRepository;
    }

    // View all custom design requests
    @GetMapping("/admin/design-requests")
    public String viewDesignRequests(Model model) {

        model.addAttribute(
            "designRequests",
            designRepository.findAll(
                Sort.by(Sort.Direction.DESC, "createdAt")
            )
        );

        return "admin/design-requests";
    }

    // Accept customer request
    @PostMapping("/admin/design-requests/accept/{id}")
    public String acceptRequest(
            @PathVariable Integer id,
            RedirectAttributes redirectAttributes) {

        CustomDesign design = designRepository.findById(id).orElse(null);

        if (design == null) {
            redirectAttributes.addFlashAttribute(
                "error", "Design request not found."
            );
            return "redirect:/admin/design-requests";
        }

        design.setStatus("ACCEPTED");
        designRepository.save(design);

        redirectAttributes.addFlashAttribute(
            "success", "Design request accepted successfully!"
        );

        return "redirect:/admin/design-requests";
    }

    // Reject customer request
    @PostMapping("/admin/design-requests/reject/{id}")
    public String rejectRequest(
            @PathVariable Integer id,
            RedirectAttributes redirectAttributes) {

        CustomDesign design = designRepository.findById(id).orElse(null);

        if (design == null) {
            redirectAttributes.addFlashAttribute(
                "error", "Design request not found."
            );
            return "redirect:/admin/design-requests";
        }

        design.setStatus("REJECTED");
        designRepository.save(design);

        redirectAttributes.addFlashAttribute(
            "success", "Design request rejected successfully!"
        );

        return "redirect:/admin/design-requests";
    }
}
