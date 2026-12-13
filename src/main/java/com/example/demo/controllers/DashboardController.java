
package com.example.demo.controllers;

import com.example.demo.models.Product;
import com.example.demo.models.Review;

import com.example.demo.services.ProductsRepository;
import com.example.demo.services.SaleRepository;
import com.example.demo.services.ReviewRepository;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final ProductsRepository productsRepository;
    private final SaleRepository saleRepository;
    private final ReviewRepository reviewRepository;

    public DashboardController(
            ProductsRepository productsRepository,
            SaleRepository saleRepository,
            ReviewRepository reviewRepository) {

        this.productsRepository = productsRepository;
        this.saleRepository = saleRepository;
        this.reviewRepository = reviewRepository;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {

        // PRODUCT STATISTICS
        List<Product> products = productsRepository.findAll();

        model.addAttribute("totalProducts", products.size());

        long goldCount = products.stream()
                .filter(p -> p.getCategory() != null
                        && p.getCategory().equalsIgnoreCase("Gold"))
                .count();

        long diamondCount = products.stream()
                .filter(p -> p.getCategory() != null
                        && p.getCategory().equalsIgnoreCase("Diamond"))
                .count();

        long silverCount = products.stream()
                .filter(p -> p.getCategory() != null
                        && p.getCategory().equalsIgnoreCase("Silver"))
                .count();

        model.addAttribute("goldCount", goldCount);
        model.addAttribute("diamondCount", diamondCount);
        model.addAttribute("silverCount", silverCount);


        // SALES STATISTICS
        var sales = saleRepository.findAll();

        model.addAttribute("sales", sales);

        double totalSales = sales.stream()
                .mapToDouble(sale -> sale.getTotalAmount() == null
                        ? 0.0 : sale.getTotalAmount())
                .sum();

        model.addAttribute("totalSales", totalSales);


        // CUSTOMER REVIEW ANALYTICS
        List<Review> reviews = reviewRepository.findAll();

        long totalReviews = reviews.size();

        model.addAttribute("totalReviews", totalReviews);

        // Average Rating
        Double averageRating = reviewRepository.getAverageRating();

        if (averageRating == null) {
            averageRating = 0.0;
        }

        model.addAttribute("averageRating", averageRating);


        // Rating-wise Review Count
        long fiveStarCount = reviews.stream()
                .filter(r -> r.getRating() == 5)
                .count();

        long fourStarCount = reviews.stream()
                .filter(r -> r.getRating() == 4)
                .count();

        long threeStarCount = reviews.stream()
                .filter(r -> r.getRating() == 3)
                .count();

        long twoStarCount = reviews.stream()
                .filter(r -> r.getRating() == 2)
                .count();

        long oneStarCount = reviews.stream()
                .filter(r -> r.getRating() == 1)
                .count();

        model.addAttribute("fiveStarCount", fiveStarCount);
        model.addAttribute("fourStarCount", fourStarCount);
        model.addAttribute("threeStarCount", threeStarCount);
        model.addAttribute("twoStarCount", twoStarCount);
        model.addAttribute("oneStarCount", oneStarCount);


        return "dashboard";
    }
}
