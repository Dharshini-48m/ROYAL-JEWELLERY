
package com.example.demo.controllers;

import java.util.List;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.models.CartItem;
import com.example.demo.models.CustomerOrder;
import com.example.demo.models.OrderItem;
import com.example.demo.models.Product;
import com.example.demo.services.CartRepository;
import com.example.demo.services.CustomerOrderRepository;
import com.example.demo.services.OrderItemRepository;
import com.example.demo.services.ProductsRepository;

@Controller
public class CheckoutController {

    private final CartRepository cartRepository;
    private final ProductsRepository productsRepository;
    private final CustomerOrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;

    public CheckoutController(
            CartRepository cartRepository,
            ProductsRepository productsRepository,
            CustomerOrderRepository orderRepository,
            OrderItemRepository orderItemRepository) {

        this.cartRepository = cartRepository;
        this.productsRepository = productsRepository;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
    }

    @GetMapping("/customer/checkout")
    public String showCheckout(
            HttpSession session,
            Model model) {

        Integer customerId =
                (Integer) session.getAttribute("customerId");

        if (customerId == null) {
            return "redirect:/customer/login";
        }

        List<CartItem> cartItems =
                cartRepository.findByCustomerId(customerId);

        if (cartItems.isEmpty()) {
            return "redirect:/customer/cart";
        }

        model.addAttribute("customerName",
                session.getAttribute("customerName"));

        model.addAttribute("customerEmail",
                session.getAttribute("customerEmail"));

        return "customer/checkout";
    }

    @Transactional
    @PostMapping("/customer/checkout")
    public String placeOrder(
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String phone,
            @RequestParam String address,
            @RequestParam String city,
            @RequestParam String state,
            @RequestParam String pincode,
            @RequestParam String paymentMethod,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Integer customerId =
                (Integer) session.getAttribute("customerId");

        if (customerId == null) {
            return "redirect:/customer/login";
        }

        if (!phone.matches("[0-9]{10}")
                || !pincode.matches("[0-9]{6}")) {

            redirectAttributes.addFlashAttribute(
                    "error", "Enter valid phone number and PIN code.");

            return "redirect:/customer/checkout";
        }

        if (!"COD".equals(paymentMethod)) {
            redirectAttributes.addFlashAttribute(
                    "error", "Invalid payment method.");

            return "redirect:/customer/checkout";
        }

        List<CartItem> cartItems =
                cartRepository.findByCustomerId(customerId);

        if (cartItems.isEmpty()) {
            redirectAttributes.addFlashAttribute(
                    "error", "Your cart is empty.");

            return "redirect:/customer/cart";
        }

        CustomerOrder order = new CustomerOrder();

        order.setCustomerId(customerId);
        order.setCustomerName(name.trim());
        order.setEmail(email.trim());
        order.setPhone(phone);
        order.setAddress(address);
        order.setCity(city);
        order.setState(state);
        order.setPincode(pincode);
        order.setPaymentMethod(paymentMethod);

        double totalAmount = 0;

        for (CartItem cartItem : cartItems) {

            Product product = productsRepository
                    .findById(cartItem.getProductId())
                    .orElse(null);

            if (product != null) {
                totalAmount +=
                        product.getPrice() * cartItem.getQuantity();
            }
        }

        if (totalAmount <= 0) {
            redirectAttributes.addFlashAttribute(
                    "error", "No valid products found in your cart.");

            return "redirect:/customer/cart";
        }

        order.setTotalAmount(totalAmount);

        CustomerOrder savedOrder =
                orderRepository.save(order);

        for (CartItem cartItem : cartItems) {

            Product product = productsRepository
                    .findById(cartItem.getProductId())
                    .orElse(null);

            if (product != null) {

                OrderItem item = new OrderItem();

                item.setOrderId(savedOrder.getId());
                item.setProductId(product.getId());
                item.setProductName(product.getName());
                item.setPrice(product.getPrice());
                item.setQuantity(cartItem.getQuantity());

                orderItemRepository.save(item);
            }
        }

        cartRepository.deleteByCustomerId(customerId);

        redirectAttributes.addFlashAttribute(
                "success",
                "Your order has been placed successfully!");

        return "redirect:/customer/orders";
    }
}
