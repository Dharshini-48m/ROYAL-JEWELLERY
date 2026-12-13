
package com.example.demo.controllers;

import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.PathVariable;

import com.example.demo.models.Review;
import com.example.demo.services.ReviewRepository;

@Controller
public class ReviewController {

    private final ReviewRepository reviewRepository;

    public ReviewController(ReviewRepository reviewRepository) {
        this.reviewRepository = reviewRepository;
    }

    // Display Customer Reviews
    @GetMapping("/reviews")
    public String showReviews(Model model) {
        model.addAttribute("reviews", reviewRepository.findAll());
        return "reviews";
    }

    // Submit Customer Review
    @PostMapping("/reviews/submit")
    @ResponseBody
    public Map<String, String> submitReview(@RequestBody Review review) {
        reviewRepository.save(review);

        return Map.of(
            "message",
            "Review submitted successfully!"
        );
    }

    // Edit Customer Review - Get Existing Review
    @GetMapping("/reviews/edit/{id}")
    public String editReview(@PathVariable Integer id, Model model) {

        Review review = reviewRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Invalid review ID"));

        model.addAttribute("review", review);

        return "review-edit";
    }

    // Update Customer Review
    @PostMapping("/reviews/update/{id}")
    public String updateReview(
            @PathVariable Integer id,
            Review updatedReview) {

        Review review = reviewRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Invalid review ID"));

        review.setCustomerName(updatedReview.getCustomerName());
        review.setRating(updatedReview.getRating());
        review.setFeedback(updatedReview.getFeedback());

        reviewRepository.save(review);

        return "redirect:/reviews";
    }

    // Delete Customer Review
    @PostMapping("/reviews/delete/{id}")
    public String deleteReview(@PathVariable Integer id) {
        reviewRepository.deleteById(id);
        return "redirect:/reviews";
    }
}
