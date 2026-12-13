
package com.example.demo.services;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.models.CustomerOrder;

public interface CustomerOrderRepository
        extends JpaRepository<CustomerOrder, Integer> {

    List<CustomerOrder> findByCustomerIdOrderByOrderDateDesc(
            Integer customerId);
}
