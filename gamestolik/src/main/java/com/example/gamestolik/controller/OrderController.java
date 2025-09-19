package com.example.gamestolik.controller;

import com.example.gamestolik.model.OrderModel;
import com.example.gamestolik.service.OrderService;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/orders")
public class OrderController {

    private static final Logger logger = LoggerFactory.getLogger(OrderController.class);
    private final OrderService orderService;

    @Autowired
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public String getAllOrders(Model model) {
        List<OrderModel> orders = orderService.findAllOrders();
        model.addAttribute("orders", orders);
        return "orders";
    }

    @PostMapping("/add")
    public String addOrder(@ModelAttribute OrderModel order) {
        orderService.addOrder(order);
        return "redirect:/orders";
    }

    @PostMapping("/update/{id}")
    @Transactional
    public String updateOrder(@PathVariable Long id, 
                             @ModelAttribute OrderModel order, 
                             RedirectAttributes redirectAttributes) {
        logger.info("Попытка обновления заказа с ID: {}", id);
        
        try {
            OrderModel existingOrder = orderService.findOrderById(id);
            if (existingOrder == null) {
                logger.warn("Заказ с ID {} не найден", id);
                redirectAttributes.addFlashAttribute("error", "Заказ не найден");
                return "redirect:/orders";
            }
            
            logger.debug("Старый статус: {}, новый статус: {}", existingOrder.getStatus(), order.getStatus());
            
            order.setId(id);
            OrderModel updatedOrder = orderService.updateOrder(order);
            
            logger.info("Заказ {} успешно обновлен на статус: {}", updatedOrder.getId(), updatedOrder.getStatus());
            redirectAttributes.addFlashAttribute("success", "Статус заказа успешно обновлен");
            
        } catch (Exception e) {
            logger.error("Ошибка при обновлении заказа {}: {}", id, e.getMessage(), e);
            redirectAttributes.addFlashAttribute("error", "Ошибка при обновлении заказа");
        }
        
        return "redirect:/orders";
    }

    @GetMapping("/delete/{id}")
    public String deleteOrder(@PathVariable Long id) {
        orderService.deleteOrder(id);
        return "redirect:/orders";
    }
}