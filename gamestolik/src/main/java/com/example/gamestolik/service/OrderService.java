package com.example.gamestolik.service;
import com.example.gamestolik.model.OrderModel;

import java.util.List;
import java.util.Optional;

public interface OrderService {
    OrderModel addOrder(OrderModel order);
    OrderModel updateOrder(OrderModel order);
    List<OrderModel> findAllOrders();
    Optional<OrderModel> getOrderById(Long id);
    void deleteOrder(Long id);
    

    List<OrderModel> findOrdersByUsername(String username);
    OrderModel findOrderById(Long id); // Удобный метод
}