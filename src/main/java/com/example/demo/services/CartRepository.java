
package com.example.demo.services;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.models.CartItem;

public interface CartRepository extends JpaRepository<CartItem, Integer> {

    List<CartItem> findByCustomerId(Integer customerId);

    CartItem findByCustomerIdAndProductId(
            Integer customerId, Integer productId);

    void deleteByCustomerIdAndProductId(
            Integer customerId, Integer productId);

    void deleteByCustomerId(Integer customerId);
}
