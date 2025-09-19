package com.example.gamestolik.repository;
import com.example.gamestolik.model.OrderModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;


public interface OrderRepository extends JpaRepository<OrderModel, Long> {
}
