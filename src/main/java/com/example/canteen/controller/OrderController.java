package com.example.canteen.controller;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.canteen.model.Category;
import com.example.canteen.model.Food;
import com.example.canteen.model.Order;
import com.example.canteen.model.OrderItem;
import com.example.canteen.model.User;
import com.example.canteen.service.CategoryService;
import com.example.canteen.service.FoodService;
import com.example.canteen.service.OrderService;

import jakarta.servlet.http.HttpSession;

@Controller
public class OrderController {

    @Autowired
    private FoodService foodService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private CategoryService categoryService;

    @GetMapping("/order-food")
    public String showOrderFoodPage(@RequestParam(value = "categoryId", required = false) Long categoryId, Model model) {
        List<Category> categories = categoryService.getAllCategories();
        List<Food> foods;
        if (categoryId != null) {
            foods = foodService.getFoodsByCategoryId(categoryId);
        } else {
            foods = foodService.getAllFoods();
        }
        Map<Category, List<Food>> foodsByCategory = categories.stream()
                .collect(Collectors.toMap(
                        category -> category,
                        category -> foods.stream()
                                .filter(food -> food.getCategory().getId().equals(category.getId()))
                                .collect(Collectors.toList())
                ));

        model.addAttribute("categories", categories);
        model.addAttribute("foodsByCategory", foodsByCategory);
        return "order-food";
    }

    @PostMapping("/add-to-cart")
    public String addToCart(@RequestParam("foodId") Long foodId,
                            @RequestParam("quantity") Integer quantity,
                            HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";  // Redirect to login if the user is not logged in
        }

        Order order = (Order) session.getAttribute("order");
        if (order == null) {
            order = new Order();
            order.setItems(new ArrayList<>()); // Initialize the items list
            order.setUser(user);  // Set the user for the order
        }

        Food food = foodService.getFoodById(foodId);
        OrderItem item = new OrderItem();
        item.setFood(food);
        item.setQuantity(quantity);
        item.setOrder(order);
        item.calculateTotalPrice(); // Calculate total price for the order item
        order.getItems().add(item);

        order.calculateTotalPrice(); // Calculate total price for the order

        session.setAttribute("order", order);
        return "redirect:/order-food";
    }

    @GetMapping("/view-cart")
    public String viewCart(HttpSession session, Model model) {
        Order order = (Order) session.getAttribute("order");
        if (order == null) {
            order = new Order();
            order.setItems(new ArrayList<>());
        } else {
            order.calculateTotalPrice(); // Ensure total price is calculated
        }
        model.addAttribute("order", order);
        model.addAttribute("totalAmount", order.getTotalPrice());
        return "cart";
    }

    @GetMapping("/payment")
    public String showPaymentPage(HttpSession session, Model model) {
        Order order = (Order) session.getAttribute("order");
        if (order == null) {
            return "redirect:/order-food";
        }
        model.addAttribute("order", order);
        return "payment";
    }

    @PostMapping("/confirm-order")
public String confirmOrder(@RequestParam("paymentOption") String paymentOption,
                           @RequestParam(value = "referenceNumber", required = false) String referenceNumber,
                           @RequestParam("additionalMessage") String additionalMessage,
                           @RequestParam("shippingAddress") String shippingAddress,
                           HttpSession session) {
    User user = (User) session.getAttribute("user");
    if (user == null) {
        return "redirect:/login";  // Redirect to login if the user is not logged in
    }

    Order order = (Order) session.getAttribute("order");
    if (order == null) {
        return "redirect:/order-food";
    }

    order.setPaymentOption(paymentOption);
    order.setReferenceNumber(referenceNumber);
    order.setAdditionalMessage(additionalMessage);
    order.setShippingAddress(shippingAddress);
    order.setStatus("Pending");
    order.setOrderDateTime(LocalDateTime.now());

    // **Subtract stock for each ordered food item**
    for (OrderItem item : order.getItems()) {
        item.getFood().subtractStock(item.getQuantity()); // Reduce stock count
        foodService.updateFood(item.getFood()); // Persist stock changes
    }

    orderService.saveOrder(order); // Save updated order
    session.removeAttribute("order");

    return "redirect:/order-history";
}

    @GetMapping("/order-history")
    public String showOrderHistory(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }
        List<Order> orders = orderService.findOrdersByUser(user);
        for (Order order : orders) {
            order.calculateTotalPrice(); // Ensure total price is calculated for each order
        }
        model.addAttribute("orders", orders);
        return "order-history";
    }

    @GetMapping("/order-details")
    public String orderDetails(@RequestParam("id") Long orderId, Model model) {
        Order order = orderService.getOrderById(orderId);
        model.addAttribute("order", order);
        return "order-details";
    }

}
