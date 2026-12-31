package com.example.canteen.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.canteen.model.Category;
import com.example.canteen.model.Food;

@Repository
public interface FoodRepository extends JpaRepository<Food, Long> {
    List<Food> findByCategory(Category category);
    List<Food> findByCategoryId(Long categoryId);
}
