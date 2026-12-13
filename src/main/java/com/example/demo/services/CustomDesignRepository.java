
package com.example.demo.services;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.models.CustomDesign;

public interface CustomDesignRepository
        extends JpaRepository<CustomDesign, Integer> {

    List<CustomDesign> findByCustomerIdOrderByCreatedAtDesc(
            Integer customerId);
}
