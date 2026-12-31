package com.example.canteen.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.canteen.model.Category;
import com.example.canteen.model.Food;
import com.example.canteen.repository.FoodRepository;

@Service
public class FoodService {

    @Autowired
    private FoodRepository foodRepository;

    public List<Food> getAllFoods() {
        return foodRepository.findAll();
    }

    public List<Food> getFoodsByCategory(Category category) {
        return foodRepository.findByCategory(category);
    }

    public Food saveFood(Food food) {
        return foodRepository.save(food);
    }

    public void deleteFood(Long id) {
        foodRepository.deleteById(id);
    }

    public void deleteFoodById(Long id) { 
        foodRepository.deleteById(id); 
    }

    public Food getFoodById(Long id) {
        return foodRepository.findById(id).orElse(null);
    }

    public List<Food> getFoodsByCategoryId(Long categoryId) { 
        return foodRepository.findByCategoryId(categoryId); 
    }

    public void updateFood(Food food) {
        if (food == null || food.getId() == null) {
            throw new IllegalArgumentException("Food or Food ID must not be null");
        }
        if (foodRepository.existsById(food.getId())) {
            foodRepository.save(food);
        } else {
            throw new IllegalArgumentException("Food with ID " + food.getId() + " does not exist");
        }
    }
}
