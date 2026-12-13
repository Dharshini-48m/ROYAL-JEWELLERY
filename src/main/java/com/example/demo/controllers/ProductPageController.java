
package com.example.demo.controllers;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Date;
import java.util.UUID;
import java.nio.file.StandardCopyOption;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.util.StringUtils;

import com.example.demo.models.Product;
import com.example.demo.services.ProductsRepository;

@Controller
public class ProductPageController {

    private final ProductsRepository repo;

    public ProductPageController(ProductsRepository repo) {
        this.repo = repo;
    }

    // Create Product Page
    @GetMapping("/products/create")
    public String showCreateProductPage() {
        return "product/create";
    }

    // Save New Product
    @PostMapping("/products/create")
    public String createProduct(
            @ModelAttribute Product product,
            @RequestParam("image") MultipartFile image)
            throws IOException {

        if (!image.isEmpty()) {

            String fileName = UUID.randomUUID() + "_"
                    + StringUtils.cleanPath(image.getOriginalFilename());

            Path uploadPath = Path.of("public");
            Files.createDirectories(uploadPath);

            Files.copy(
                    image.getInputStream(),
                    uploadPath.resolve(fileName),
                    StandardCopyOption.REPLACE_EXISTING
            );

            product.setImageFileName(fileName);
        }

        product.setCreatedAt(new Date());
        repo.save(product);

        return "redirect:/products/create";
    }

    // Product Listing Page
    @GetMapping("/products/list")
    public String showProductList(Model model) {
        model.addAttribute("products", repo.findAll());
        return "product/list";
    }

    // Delete Product
    @PostMapping("/products/delete/{id}")
    public String deleteProduct(@PathVariable int id) {
        repo.deleteById(id);
        return "redirect:/products/list";
    }

    // Edit Product Page
    @GetMapping("/products/edit/{id}")
    public String showEditProductPage(
            @PathVariable int id, Model model) {

        Product product = repo.findById(id).orElseThrow();
        model.addAttribute("product", product);

        return "product/edit";
    }

    // Update Product
    @PostMapping("/products/edit/{id}")
    public String updateProduct(
            @PathVariable int id,
            @ModelAttribute Product product,
            @RequestParam(value = "image", required = false)
            MultipartFile image)
            throws IOException {

        Product existingProduct = repo.findById(id).orElseThrow();

        existingProduct.setName(product.getName());
        existingProduct.setBrand(product.getBrand());
        existingProduct.setCategory(product.getCategory());
        existingProduct.setPrice(product.getPrice());
        existingProduct.setDescription(product.getDescription());

        // Update Image
        if (image != null && !image.isEmpty()) {

            String fileName = UUID.randomUUID() + "_"
                    + StringUtils.cleanPath(image.getOriginalFilename());

            Path uploadPath = Path.of("public");
            Files.createDirectories(uploadPath);

            Files.copy(
                    image.getInputStream(),
                    uploadPath.resolve(fileName),
                    StandardCopyOption.REPLACE_EXISTING
            );

            existingProduct.setImageFileName(fileName);
        }

        repo.save(existingProduct);

        return "redirect:/products/list";
    }
}
