package com.example.gamestolik.model;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "categories")
public class CategoryModel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    // Поля для отслеживания создателя и модерации
    @Column(length = 500)
    private String createdBy; // имя пользователя, создавшего категорию
    
    @Column(name = "moderated", nullable = false, columnDefinition = "boolean default false")
    private boolean moderated = false; // статус модерации

    @OneToMany(mappedBy = "category")
    private List<GameModel> games;

    public CategoryModel() {}
    public CategoryModel(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public List<GameModel> getGames() { return games; }
    public void setGames(List<GameModel> games) { this.games = games; }

    // Геттеры и сеттеры для отслеживания создателя и модерации
    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }

    public boolean isModerated() { return moderated; }
    public void setModerated(boolean moderated) { this.moderated = moderated; }

}