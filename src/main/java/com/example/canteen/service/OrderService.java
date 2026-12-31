package com.example.canteen.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.canteen.model.Order;
import com.example.canteen.model.User;
import com.example.canteen.repository.OrderRepository;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    // Create a new order
    public Order createOrder(Order order) {
        return orderRepository.save(order);
    }

    // Delete an order by ID
    public void deleteOrder(Long orderId) {
        orderRepository.deleteById(orderId);
    }

    // Update an order's status
    public Order updateOrderStatus(Long orderId, String status) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order != null) {
            order.setStatus(status);
            return orderRepository.save(order);
        }
        return null;
    }

    // Find an order by ID
    public Order getOrderById(Long id) {
        return orderRepository.findById(id).orElse(null);
    }

    // Get all orders
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    // Find orders by user ID
    public List<Order> getOrdersByUserId(Long userId) {
        return orderRepository.findByUserId(userId);
    }

    // Find orders by status
    public List<Order> getOrdersByStatus(String status) {
        return orderRepository.findByStatus(status);
    }

    // Find orders by status within a date range
    public List<Order> getOrdersByStatusAndDateRange(String status, LocalDateTime startDate, LocalDateTime endDate) {
        return orderRepository.findByStatusAndOrderDateTimeBetween(status, startDate, endDate);
    }

    
    // Find orders by user
    public List<Order> findOrdersByUser(User user) {
        return orderRepository.findByUser(user);
    }
    public void saveOrder(Order order) { 
        orderRepository.save(order); 
    }

    public void deleteOrderById(Long id) { 
        orderRepository.deleteById(id); 
    }
}
