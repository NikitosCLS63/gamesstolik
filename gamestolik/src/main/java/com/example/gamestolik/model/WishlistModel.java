package com.example.gamestolik.model;

import jakarta.persistence.*;

@Entity
@Table(name = "wishlists")
public class WishlistModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Связь с пользователем
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private UserModel user;

    // Связь с игрой
    @ManyToOne
    @JoinColumn(name = "game_id", nullable = false)
    private GameModel game;

    public WishlistModel() {}

    public WishlistModel(UserModel user, GameModel game) {
        this.user = user;
        this.game = game;
    }


    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public UserModel getUser() { return user; }
    public void setUser(UserModel user) { this.user = user; }

    public GameModel getGame() { return game; }
    public void setGame(GameModel game) { this.game = game; }
}
