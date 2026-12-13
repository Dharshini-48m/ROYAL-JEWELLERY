
package com.example.demo.controllers;

import java.util.List;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.models.CustomerOrder;
import com.example.demo.services.CustomerOrderRepository;

@Controller
public class OrderController {

    private final CustomerOrderRepository orderRepository;

    public OrderController(CustomerOrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @GetMapping("/customer/orders")
    public String showMyOrders(
            HttpSession session,
            Model model) {

        Integer customerId =
                (Integer) session.getAttribute("customerId");

        if (customerId == null) {
            return "redirect:/customer/login";
        }

        List<CustomerOrder> orders =
                orderRepository.findByCustomerIdOrderByOrderDateDesc(
                        customerId);

        model.addAttribute("orders", orders);

        return "customer/orders";
    }

    @PostMapping("/customer/orders/cancel")
    public String cancelOrder(
            @RequestParam Integer orderId,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Integer customerId =
                (Integer) session.getAttribute("customerId");

        if (customerId == null) {
            return "redirect:/customer/login";
        }

        CustomerOrder order =
                orderRepository.findById(orderId).orElse(null);

        if (order == null ||
                !order.getCustomerId().equals(customerId)) {

            redirectAttributes.addFlashAttribute(
                    "error", "Order not found.");

            return "redirect:/customer/orders";
        }

        if (!"PLACED".equals(order.getStatus())) {
            redirectAttributes.addFlashAttribute(
                    "error", "This order cannot be cancelled.");

            return "redirect:/customer/orders";
        }

        order.setStatus("CANCELLED");
        orderRepository.save(order);

        redirectAttributes.addFlashAttribute(
                "success", "Your order has been cancelled successfully!");

        return "redirect:/customer/orders";
    }
}
