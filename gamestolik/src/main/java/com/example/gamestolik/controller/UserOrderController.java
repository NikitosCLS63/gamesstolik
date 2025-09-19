package com.example.gamestolik.controller;

import com.example.gamestolik.model.OrderModel;
import com.example.gamestolik.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/my-orders")
public class UserOrderController {

    private final OrderService orderService;

    @Autowired
    public UserOrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public String getMyOrders(Model model, Authentication authentication) {
        String username = authentication.getName();
        List<OrderModel> orders = orderService.findOrdersByUsername(username);
        model.addAttribute("orders", orders);
        return "my-orders";
    }

    @GetMapping("/{id}")
    public String getOrderDetails(@PathVariable Long id, Model model, Authentication authentication) {
        String username = authentication.getName();
        OrderModel order = orderService.findOrderById(id);
        
        // Проверяем, что заказ принадлежит текущему пользователю
        if (order == null || !order.getUser().getUsername().equals(username)) {
            return "redirect:/my-orders";
        }
        
        model.addAttribute("order", order);
        return "my-order-details";
    }
}