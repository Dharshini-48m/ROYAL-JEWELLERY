
package com.example.demo.controllers;

import com.example.demo.models.Sale;
import com.example.demo.services.SaleRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

@Controller
public class SaleController {

    private final SaleRepository saleRepository;

    public SaleController(SaleRepository saleRepository) {
        this.saleRepository = saleRepository;
    }

    @GetMapping("/sales")
    public String salesPage(Model model) {

        model.addAttribute("sales", saleRepository.findAll());

        model.addAttribute("totalSales",
                saleRepository.findAll().stream()
                .mapToDouble(Sale::getTotalAmount)
                .sum());

        return "sales/list";
    }

    @GetMapping("/sales/create")
    public String createSalePage(Model model) {
        model.addAttribute("sale", new Sale());
        return "sales/create";
    }

    @PostMapping("/sales/create")
    public String saveSale(@ModelAttribute Sale sale) {

        sale.setTotalAmount(sale.getPrice() * sale.getQuantity());

        saleRepository.save(sale);

        return "redirect:/sales";
    }
}
