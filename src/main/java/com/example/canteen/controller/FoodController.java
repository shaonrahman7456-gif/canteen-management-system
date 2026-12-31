package com.example.canteen.controller;

import java.io.IOException;
import java.sql.Blob;
import java.sql.SQLException;

import javax.sql.rowset.serial.SerialBlob;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import com.example.canteen.model.Category;
import com.example.canteen.model.Food;
import com.example.canteen.service.CategoryService;
import com.example.canteen.service.FoodService;

@Controller
public class FoodController {

    @Autowired
    private FoodService foodService;

    @Autowired
    private CategoryService categoryService;

    @GetMapping("/add-food")
    public String showAddFoodForm(Model model) {
        model.addAttribute("food", new Food());
        model.addAttribute("categories", categoryService.getAllCategories());
        return "add-food";
    }

    @PostMapping("/add-food")
    public String addFood(@ModelAttribute("food") Food food, @RequestParam("photo") MultipartFile photoFile) throws IOException, SQLException {
        if (food.getOriginalPrice() != null && (food.getPrice() == null || food.getOriginalPrice() <= food.getPrice())) food.setOriginalPrice(null);
        if (!photoFile.isEmpty()) {
            byte[] bytes = photoFile.getBytes();
            Blob blob = new SerialBlob(bytes);
            food.setImage(blob);
        }
        foodService.saveFood(food);
        return "redirect:/view-inventory";
    }

    @GetMapping("/view-inventory")
    public String viewInventory(Model model) {
        model.addAttribute("foods", foodService.getAllFoods());
        model.addAttribute("categories", categoryService.getAllCategories());
        return "view-inventory";
    }

    @GetMapping("/foods-by-category")
    public String getFoodsByCategory(@RequestParam("categoryId") Long categoryId, Model model) {
        Category category = categoryService.getCategoryById(categoryId);
        if (category != null) {
            model.addAttribute("foods", foodService.getFoodsByCategory(category));
        } else {
            model.addAttribute("foods", foodService.getAllFoods());
        }
        model.addAttribute("categories", categoryService.getAllCategories());
        return "view-inventory";
    }

    @GetMapping("/display-image")
    @ResponseBody
    public ResponseEntity<byte[]> displayImage(@RequestParam("id") long id) throws SQLException {
        Food food = foodService.getFoodById(id);
        byte[] imageBytes = null;
        if (food == null || food.getImage() == null) return ResponseEntity.notFound().build();
        if (food.getImage() != null) {
            imageBytes = food.getImage().getBytes(1, (int) food.getImage().length());
        }
        return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG).body(imageBytes);
    }
    @GetMapping("/update-food")
    public String showUpdateFoodPage(Model model) {
    model.addAttribute("foods", foodService.getAllFoods());
    model.addAttribute("categories", categoryService.getAllCategories());
    return "update-food";
    }
 
    @PostMapping("/update-food")
    public String updateFood(@RequestParam("foodId") Long foodId,
                             @RequestParam("name") String name,
                             @RequestParam("price") Double price,
                             @RequestParam(value = "originalPrice", required = false) Double originalPrice,
                             @RequestParam("category") Long categoryId,
                             @RequestParam("rating") Integer rating) {
        Food food = foodService.getFoodById(foodId);
        if (food != null) {
            Category category = categoryService.getCategoryById(categoryId);
            food.setName(name);
            food.setPrice(price);
            food.setOriginalPrice(originalPrice != null && originalPrice > price ? originalPrice : null);
            food.setCategory(category);
            food.setRating(rating); // Set the new rating
            foodService.saveFood(food);
        }
        return "redirect:/update-food";
    }
    
    @GetMapping("/delete-food")
public String showDeleteFoodPage(Model model) {
    model.addAttribute("foods", foodService.getAllFoods());
    return "delete-food";
}

    @PostMapping("/delete-food")
    public String deleteFood(@RequestParam("foodId") Long foodId) {
    foodService.deleteFoodById(foodId);
    return "redirect:/delete-food";
    }


}
