
package com.example.demo.controllers;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.models.CartItem;
import com.example.demo.models.Product;
import com.example.demo.services.CartRepository;
import com.example.demo.services.ProductsRepository;

@Controller
public class CartController {

    private final CartRepository cartRepository;
    private final ProductsRepository productsRepository;

    public CartController(
            CartRepository cartRepository,
            ProductsRepository productsRepository) {

        this.cartRepository = cartRepository;
        this.productsRepository = productsRepository;
    }

    // Add Product to Cart
    @PostMapping("/customer/cart/add")
    public String addToCart(
            @RequestParam Integer productId,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Integer customerId =
                (Integer) session.getAttribute("customerId");

        if (customerId == null) {
            return "redirect:/customer/login";
        }

        Product product =
                productsRepository.findById(productId).orElse(null);

        if (product == null) {
            redirectAttributes.addFlashAttribute(
                    "error", "Product not found.");
            return "redirect:/products/list";
        }

        CartItem cartItem =
                cartRepository.findByCustomerIdAndProductId(
                        customerId, productId);

        if (cartItem == null) {
            cartItem = new CartItem();
            cartItem.setCustomerId(customerId);
            cartItem.setProductId(productId);
            cartItem.setQuantity(1);
        } else {
            cartItem.setQuantity(cartItem.getQuantity() + 1);
        }

        cartRepository.save(cartItem);

        redirectAttributes.addFlashAttribute(
                "success", "Product added to your cart!");

        return "redirect:/customer/cart";
    }

    // View Shopping Cart
    @GetMapping("/customer/cart")
    public String viewCart(
            HttpSession session,
            Model model) {

        Integer customerId =
                (Integer) session.getAttribute("customerId");

        if (customerId == null) {
            return "redirect:/customer/login";
        }

        List<CartItem> cartItems =
                cartRepository.findByCustomerId(customerId);

        List<Map<String, Object>> cartProducts =
                new ArrayList<>();

        for (CartItem item : cartItems) {

            Product product = productsRepository
                    .findById(item.getProductId())
                    .orElse(null);

            if (product != null) {
                Map<String, Object> cartData = new HashMap<>();
                cartData.put("cartItem", item);
                cartData.put("product", product);

                cartProducts.add(cartData);
            }
        }

        model.addAttribute("cartProducts", cartProducts);

        return "customer/cart";
    }

    // Update Product Quantity
    @PostMapping("/customer/cart/update")
    public String updateQuantity(
            @RequestParam Integer cartItemId,
            @RequestParam Integer quantity,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Integer customerId =
                (Integer) session.getAttribute("customerId");

        if (customerId == null) {
            return "redirect:/customer/login";
        }

        CartItem item =
                cartRepository.findById(cartItemId).orElse(null);

        if (item == null ||
                !item.getCustomerId().equals(customerId)) {

            redirectAttributes.addFlashAttribute(
                    "error", "Cart item not found.");

            return "redirect:/customer/cart";
        }

        if (quantity < 1 || quantity > 99) {
            redirectAttributes.addFlashAttribute(
                    "error", "Quantity must be between 1 and 99.");

            return "redirect:/customer/cart";
        }

        item.setQuantity(quantity);
        cartRepository.save(item);

        redirectAttributes.addFlashAttribute(
                "success", "Cart quantity updated successfully!");

        return "redirect:/customer/cart";
    }

    // Remove Product from Cart
    @PostMapping("/customer/cart/remove")
    public String removeFromCart(
            @RequestParam Integer cartItemId,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Integer customerId =
                (Integer) session.getAttribute("customerId");

        if (customerId == null) {
            return "redirect:/customer/login";
        }

        CartItem item =
                cartRepository.findById(cartItemId).orElse(null);

        if (item == null ||
                !item.getCustomerId().equals(customerId)) {

            redirectAttributes.addFlashAttribute(
                    "error", "Cart item not found.");

            return "redirect:/customer/cart";
        }

        cartRepository.delete(item);

        redirectAttributes.addFlashAttribute(
                "success", "Product removed from cart!");

        return "redirect:/customer/cart";
    }
}
