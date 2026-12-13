
package com.example.demo.services;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.demo.models.Sale;

public interface SaleRepository extends JpaRepository<Sale, Integer> {

}

