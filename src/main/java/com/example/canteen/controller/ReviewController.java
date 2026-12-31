package com.example.canteen.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.canteen.model.Food;
import com.example.canteen.model.Review;
import com.example.canteen.model.User;
import com.example.canteen.service.FoodService;
import com.example.canteen.service.ReviewService;
import com.example.canteen.service.UserService;

import jakarta.servlet.http.HttpSession;

@Controller
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    @Autowired
    private FoodService foodService;

    @Autowired
    private UserService userService;

    // Method to show the review dashboard
    @GetMapping("/review-dashboard")
    public String showReviewDashboard(Model model) {
        List<Food> products = foodService.getAllFoods();
        model.addAttribute("products", products); // Add the list of products
        return "review-dashboard";
    }

    // Method to show the form for adding a review
    @GetMapping("/reviews/add/{productId}")
    public String showAddReviewPage(@PathVariable("productId") Long productId, Model model, HttpSession session) {
        User currentUser = (User) session.getAttribute("user");
        if (currentUser == null) return "redirect:/login";
        Food product = foodService.getFoodById(productId);
        if (product == null) return "redirect:/review-dashboard";
        model.addAttribute("product", product);
        model.addAttribute("currentUser", currentUser); // Add current user to the model
        return "add-review";
    }

    // Method to handle the submission of a review
    @PostMapping("/reviews")
    public String addReview(@RequestParam("productId") Long productId,
                            @RequestParam("rating") Integer rating,
                            @RequestParam("comment") String comment,
                            HttpSession session) {
        User currentUser = (User) session.getAttribute("user"); // Get current user from session
        if (currentUser == null) return "redirect:/login";
        if (rating == null || rating < 1 || rating > 5 || comment == null || comment.isBlank() || comment.length() > 250) return "redirect:/reviews/add/" + productId + "?invalid";
        Food product = foodService.getFoodById(productId); // Fetch the Food object by productId

        if (product != null && currentUser != null) {
            Review review = new Review();
            review.setProduct(product); // Set the Food object
            review.setUser(currentUser); // Set the User object
            review.setRating(rating);
            review.setComment(comment.trim());
            reviewService.saveReview(review);
        }
        return "redirect:/reviews";
    }

    // Method to show all reviews
    @GetMapping("/reviews")
    public String showAllReviews(Model model) {
        List<Review> reviews = reviewService.getAllReviews();
        model.addAttribute("reviews", reviews);
        return "reviews-list";
    }
}
