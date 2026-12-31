package com.example.canteen.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.canteen.model.Review;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByProductId(Long productId);
}
