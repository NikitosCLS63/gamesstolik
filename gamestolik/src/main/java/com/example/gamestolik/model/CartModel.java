package com.example.gamestolik.model;

import jakarta.persistence.*;

@Entity
@Table(name = "cart_items")
public class CartModel {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private UserModel user;
    
    @ManyToOne
    @JoinColumn(name = "game_id", nullable = false)
    private GameModel game;
    
    private int quantity = 1;
    
    public CartModel() {}
    
    public CartModel(UserModel user, GameModel game, int quantity) {
        this.user = user;
        this.game = game;
        this.quantity = quantity;
    }
    
    // Геттеры и сеттеры
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public UserModel getUser() { return user; }
    public void setUser(UserModel user) { this.user = user; }
    
    public GameModel getGame() { return game; }
    public void setGame(GameModel game) { this.game = game; }
    
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    
    // Метод для получения общей суммы
    public double getTotalPrice() {
        return game != null ? game.getPrice() * quantity : 0.0;
    }
}