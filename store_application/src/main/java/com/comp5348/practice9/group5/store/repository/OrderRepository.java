package com.comp5348.practice9.group5.store.repository;

import com.comp5348.practice9.group5.store.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findAllByUser_Id(Long userId);
    List<Order> findAllByProduct_Id(Long productId);
}
