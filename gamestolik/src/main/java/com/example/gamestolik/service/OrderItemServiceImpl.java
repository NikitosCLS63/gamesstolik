package com.example.gamestolik.service;
import com.example.gamestolik.model.OrderItemModel;
import com.example.gamestolik.repository.OrderItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class OrderItemServiceImpl implements OrderItemService {

    private final OrderItemRepository orderItemRepository;

    @Autowired
    public OrderItemServiceImpl(OrderItemRepository orderItemRepository) {
        this.orderItemRepository = orderItemRepository;
    }

    @Override
    public OrderItemModel addOrderItem(OrderItemModel orderItem) {
        return orderItemRepository.save(orderItem);
    }

    @Override
    public OrderItemModel updateOrderItem(OrderItemModel orderItem) {
        OrderItemModel existing = orderItemRepository.findById(orderItem.getId())
                .orElseThrow(() -> new RuntimeException("OrderItem not found"));
        existing.setGame(orderItem.getGame());
        existing.setQuantity(orderItem.getQuantity());
        existing.setPrice(orderItem.getPrice());
        return orderItemRepository.save(existing);
    }

    @Override
    public List<OrderItemModel> findAllOrderItems() {
        return orderItemRepository.findAll();
    }

    @Override
    public Optional<OrderItemModel> getOrderItemById(Long id) {
        return orderItemRepository.findById(id);
    }

    @Override
    public void deleteOrderItem(Long id) {
        orderItemRepository.deleteById(id);
    }
}
