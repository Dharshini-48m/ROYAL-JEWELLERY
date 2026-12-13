
package com.example.demo.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;

import com.example.demo.models.GiftBooking;
import com.example.demo.services.GiftBookingRepository;

@Controller
public class GiftBookingController {

    private final GiftBookingRepository repository;

    public GiftBookingController(GiftBookingRepository repository) {
        this.repository = repository;
    }

    // Customer Gift Booking Page
    @GetMapping("/customer/gift-booking")
    public String giftBooking() {
        return "customer/gift-booking";
    }

    // Save Gift Booking
    @PostMapping("/customer/gift-booking")
    public String submitGiftBooking(
            @ModelAttribute GiftBooking booking,
            Model model) {

        repository.save(booking);

        model.addAttribute("successMessage",
                "Your Gift Booking Submitted Successfully!");

        return "customer/gift-booking";
    }

    // Admin View All Gift Bookings
    @GetMapping("/admin/gift-bookings")
    public String viewGiftBookings(Model model) {

        model.addAttribute("bookings", repository.findAll());

        return "admin/gift-bookings";
    }

    // Cancel Gift Booking
    @PostMapping("/admin/gift-bookings/cancel/{id}")
    public String cancelGiftBooking(@PathVariable Integer id) {

        GiftBooking booking = repository.findById(id).orElse(null);

        if (booking != null) {
            booking.setStatus("Cancelled");
            repository.save(booking);
        }

        return "redirect:/admin/gift-bookings";
    }
}
