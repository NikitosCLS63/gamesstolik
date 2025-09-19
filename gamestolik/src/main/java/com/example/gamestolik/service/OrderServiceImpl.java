package com.example.gamestolik.service;
import com.example.gamestolik.model.OrderModel;
import com.example.gamestolik.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

@Service
public class OrderServiceImpl implements OrderService {

    private static final Logger logger = LoggerFactory.getLogger(OrderServiceImpl.class);
    private final OrderRepository orderRepository;

    @Autowired
    public OrderServiceImpl(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Override
    public OrderModel addOrder(OrderModel order) {
        return orderRepository.save(order);
    }

    @Override
    @Transactional
    public OrderModel updateOrder(OrderModel order) {
        logger.info("Обновление заказа с ID: {}", order.getId());
        
        OrderModel existing = orderRepository.findById(order.getId())
                .orElseThrow(() -> {
                    logger.error("Заказ с ID {} не найден", order.getId());
                    return new RuntimeException("Заказ не найден");
                });
                
        logger.debug("Текущий статус заказа: {}", existing.getStatus());
        

        if (order.getCreatedAt() != null) {
            existing.setCreatedAt(order.getCreatedAt());
        }
        if (order.getStatus() != null) {
            existing.setStatus(order.getStatus());
        }
        if (order.getUser() != null) {
            existing.setUser(order.getUser());
        }
        if (order.getTotalPrice() > 0) {
            existing.setTotalPrice(order.getTotalPrice());
        }
        if (order.getDeliveryAddress() != null) {
            existing.setDeliveryAddress(order.getDeliveryAddress());
        }
        
        logger.debug("Новый статус заказа: {}", existing.getStatus());
        
        try {
            OrderModel savedOrder = orderRepository.save(existing);
            logger.info("Заказ {} успешно обновлен. Статус: {}", savedOrder.getId(), savedOrder.getStatus());
            return savedOrder;
        } catch (Exception e) {
            logger.error("Ошибка при сохранении заказа: {}", e.getMessage(), e);
            throw e;
        }
    }


    @Override
    public List<OrderModel> findAllOrders() {
        return orderRepository.findAll();
    }

    @Override
    public Optional<OrderModel> getOrderById(Long id) {
        return orderRepository.findById(id);
    }

    @Override
    public void deleteOrder(Long id) {
        orderRepository.deleteById(id);
    }
    
    @Override
    public List<OrderModel> findOrdersByUsername(String username) {
        return orderRepository.findAll().stream()
                .filter(order -> order.getUser() != null && username.equals(order.getUser().getEmail()))
                .toList();
    }
    
    @Override
    public OrderModel findOrderById(Long id) {
        return orderRepository.findById(id).orElse(null);
    }
}
