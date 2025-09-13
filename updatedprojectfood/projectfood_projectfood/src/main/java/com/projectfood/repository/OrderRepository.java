package com.projectfood.repository;

import com.projectfood.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByUserId(Long userId);

    List<Order> findByUserIdAndStatusNot(Long userId, String status);

    List<Order> findByStatus(String status);

    List<Order> findByStatusIn(List<String> statuses);

    List<Order> findByUserIdAndStatus(Long userId, String status);
}
