package com.example.canteen.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminDashboardController {

    @GetMapping("/")
    public String home() {
        return "redirect:/welcome";
    }

    // @Autowired
    // private ProductService productService;

    // @Autowired
    // private OrderService orderService;

    // @Autowired
    // private ReviewService reviewService;

    // @GetMapping("/admindashboard")
    // public String showAdminDashboard(Model model) {
    //     return "admin-dashboard";
    // }

 // Show manage food page 
        @GetMapping("/manage-food") 
        public String manageFood() { 
            return "manage-food";
        }
    // @GetMapping("/view-orders")
    // public String viewOrders(Model model) {
    //     model.addAttribute("orders", orderService.getAllOrders());
    //     return "view-orders";
    // }

    // @GetMapping("/manage-reviews")
    // public String manageReviews(Model model) {
    //     model.addAttribute("highestRated", reviewService.getHighestRatedProducts());
    //     model.addAttribute("lowestRated", reviewService.getLowestRatedProducts());
    //     return "manage-reviews";
    // }

    // @GetMapping("/view-inventory")
    // public String viewInventory(Model model) {
    //     model.addAttribute("inventory", productService.getInventory());
    //     return "view-inventory";
    // }
    @GetMapping("/welcome")
public String showWelcomePage() {
    return "welcome"; // Loads welcome.html
}
  
}

