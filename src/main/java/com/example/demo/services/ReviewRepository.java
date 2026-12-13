
package com.example.demo.services;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.example.demo.models.Review;

public interface ReviewRepository extends JpaRepository<Review, Integer> {

    // Calculate average customer rating
    @Query("SELECT COALESCE(AVG(r.rating), 0) FROM Review r")
    Double getAverageRating();

}
