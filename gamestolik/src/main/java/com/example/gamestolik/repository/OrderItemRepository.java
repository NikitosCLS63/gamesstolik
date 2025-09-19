package com.example.gamestolik.repository;
import com.example.gamestolik.model.OrderItemModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;


public interface OrderItemRepository extends JpaRepository<OrderItemModel, Long> {
}
