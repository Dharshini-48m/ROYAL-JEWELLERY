
package com.example.demo.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import com.example.demo.models.Stock;
import com.example.demo.services.StockRepository;

@Controller
public class StockController {

    private final StockRepository stockRepository;

    public StockController(StockRepository stockRepository) {
        this.stockRepository = stockRepository;
    }

    @GetMapping("/stock")
    public String viewStock(Model model) {
        model.addAttribute("stocks", stockRepository.findAll());
        return "stock/list";
    }

    @GetMapping("/stock/create")
    public String createStock(Model model) {
        model.addAttribute("stock", new Stock());
        return "stock/create";
    }

    @PostMapping("/stock/create")
    public String saveStock(@ModelAttribute Stock stock) {
        stockRepository.save(stock);
        return "redirect:/stock";
    }

    @GetMapping("/stock/delete/{id}")
    public String deleteStock(@PathVariable Integer id) {
        stockRepository.deleteById(id);
        return "redirect:/stock";
    }
}

