package com.example.gamestolik.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;

@Entity
@Table(name = "order_items")
public class OrderItemModel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Min(value = 1, message = "Количество должно быть минимум 1")
    private int quantity;

    private double price;

    @ManyToOne
    @JoinColumn(name = "order_id")
    private OrderModel order;

    @ManyToOne
    @JoinColumn(name = "game_id")
    private GameModel game;

    public OrderItemModel() {}
    public OrderItemModel(Long id, int quantity, double price) {
        this.id = id;
        this.quantity = quantity;
        this.price = price;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public OrderModel getOrder() { return order; }
    public void setOrder(OrderModel order) { this.order = order; }

    public GameModel getGame() { return game; }
    public void setGame(GameModel game) { this.game = game; }

}
