package com.example.gamestolik.service;

import com.example.gamestolik.model.OrderItemModel;

import java.util.List;
import java.util.Optional;

public interface OrderItemService {
    OrderItemModel addOrderItem(OrderItemModel orderItem);
    OrderItemModel updateOrderItem(OrderItemModel orderItem);
    List<OrderItemModel> findAllOrderItems();
    Optional<OrderItemModel> getOrderItemById(Long id);
    void deleteOrderItem(Long id);
}