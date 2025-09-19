package com.example.gamestolik.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

@Entity
@Table(name = "reviews")
public class ReviewModel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Текст отзыва обязателен")
    private String text;

    @Min(1) @Max(5)
    private int rating;

    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    @ManyToOne
    @JoinColumn(name = "game_id")
    private GameModel game;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private UserModel user;

    public ReviewModel() {}
    public ReviewModel(Long id, String text, int rating) {
        this.id = id;
        this.text = text;
        this.rating = rating;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }

    public GameModel getGame() { return game; }
    public void setGame(GameModel game) { this.game = game; }

    public UserModel getUser() { return user; }
    public void setUser(UserModel user) { this.user = user; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

}