package com.example.canteen.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.canteen.model.Order;
import com.example.canteen.model.User;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByStatus(String status);
    List<Order> findByUserId(Long userId);
    List<Order> findByStatusAndOrderDateTimeBetween(String status, LocalDateTime startDate, LocalDateTime endDate);
    List<Order> findByUser(User user);
}
