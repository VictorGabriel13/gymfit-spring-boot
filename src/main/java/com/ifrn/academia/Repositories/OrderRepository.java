package com.ifrn.academia.Repositories;

import com.ifrn.academia.Models.OrderModel;
import com.ifrn.academia.entities.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<OrderModel, Long> {
    List<OrderModel> findByUserEmailOrderByIdDesc(String email);

    List<OrderModel> findByStatusOrderByIdDesc(OrderStatus status);
}