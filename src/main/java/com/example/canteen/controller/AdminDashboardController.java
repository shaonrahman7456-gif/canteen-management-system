package com.example.canteen.controller;

import com.example.canteen.service.CategoryService;
import com.example.canteen.service.FoodService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminDashboardController {
    private final CategoryService categories;
    private final FoodService foods;

    public AdminDashboardController(CategoryService categories, FoodService foods) {
        this.categories = categories;
        this.foods = foods;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/welcome";
    }

    @GetMapping("/welcome")
    public String showWelcomePage(Model model) {
        model.addAttribute("categories", categories.getAllCategories());
        model.addAttribute("foods", foods.getAllFoods());
        return "welcome";
    }

    @GetMapping("/manage-food")
    public String manageFood() {
        return "manage-food";
    }
}
