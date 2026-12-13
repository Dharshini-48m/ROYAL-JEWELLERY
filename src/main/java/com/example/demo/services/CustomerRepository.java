
package com.example.demo.services;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.demo.models.Customer;

public interface CustomerRepository extends JpaRepository<Customer, Integer> {

    boolean existsByEmail(String email);

    Customer findByEmail(String email);
}
