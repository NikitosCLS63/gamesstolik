package com.example.gamestolik.controller;

import com.example.gamestolik.model.OrderItemModel;
import com.example.gamestolik.service.OrderItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/order-items")
public class OrderItemController {

    private final OrderItemService orderItemService;

    @Autowired
    public OrderItemController(OrderItemService orderItemService) {
        this.orderItemService = orderItemService;
    }

    @GetMapping
    public String getAllOrderItems(Model model) {
        List<OrderItemModel> items = orderItemService.findAllOrderItems();
        model.addAttribute("items", items);
        return "order-items";
    }

    @PostMapping("/add")
    public String addOrderItem(@ModelAttribute OrderItemModel item) {
        orderItemService.addOrderItem(item);
        return "redirect:/order-items";
    }

    @PostMapping("/update/{id}")
    public String updateOrderItem(@PathVariable Long id, @ModelAttribute OrderItemModel item) {
        item.setId(id);
        orderItemService.updateOrderItem(item);
        return "redirect:/order-items";
    }

    @GetMapping("/delete/{id}")
    public String deleteOrderItem(@PathVariable Long id) {
        orderItemService.deleteOrderItem(id);
        return "redirect:/order-items";
    }
}
