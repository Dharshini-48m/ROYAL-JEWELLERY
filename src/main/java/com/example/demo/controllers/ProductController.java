
package com.example.demo.controllers;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

import com.example.demo.services.ProductsRepository;
import com.example.demo.models.Product;

@RestController
public class ProductController {
    private final ProductsRepository repo;

    public ProductController(ProductsRepository repo) {
        this.repo = repo;
    }

    @GetMapping("/products")
    public List<Product> getProducts() {
        return repo.findAll();
    }

    @PostMapping("/products")
    public void addProduct(@RequestBody Product product) {
        repo.save(product);
    }

    // Update existing product image filename
    @PutMapping("/products/{id}")
    public void updateProduct(
            @PathVariable int id,
            @RequestBody Product product) {

        Product existingProduct = repo.findById(id).orElseThrow();

        existingProduct.setImageFileName(product.getImageFileName());

        repo.save(existingProduct);
    }
}
