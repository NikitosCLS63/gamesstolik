package com.example.gamestolik.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

import java.util.List;

@Entity
@Table(name = "games")
public class GameModel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Название обязательно")
    @Column(length = 500)
    private String title;

    @Column(length = 200)
    private String genre;

    @Min(value = 1, message = "Цена должна быть больше 0")
    private double price;

    @Column(length = 2000)
    private String description;

    @Min(value = 0, message = "Остаток не может быть отрицательным")
    private int stock;

    // Поля для изображений
    @Column(length = 1000)
    private String imagePath; // путь к основному изображению
    
    @Column(length = 2000)
    private String imageUrl;  //  для отображения
    
    @Column(length = 1000)
    private String originalFileName; //  имя файла

    // Поля для отслеживания создателя и модерации
    @Column(length = 500)
    private String createdBy; // имя пользователя, создавшего игру
    
    @Column(name = "moderated", nullable = false, columnDefinition = "boolean default false")
    private boolean moderated = false; // статус модерации

    @ManyToOne
    @JoinColumn(name = "category_id")
    private CategoryModel category;

    @OneToMany(mappedBy = "game")
    private List<OrderItemModel> orderItems;

    @OneToMany(mappedBy = "game")
    private List<ReviewModel> reviews;

    public GameModel() {}

    public GameModel(Long id, String title, double price, int stock) {
        this.id = id;
        this.title = title;
        this.price = price;
        this.stock = stock;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    public CategoryModel getCategory() { return category; }
    public void setCategory(CategoryModel category) { this.category = category; }

    public List<OrderItemModel> getOrderItems() { return orderItems; }
    public void setOrderItems(List<OrderItemModel> orderItems) { this.orderItems = orderItems; }

    public List<ReviewModel> getReviews() { return reviews; }
    public void setReviews(List<ReviewModel> reviews) { this.reviews = reviews; }

    // Геттеры и сеттеры для изображений
    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getOriginalFileName() { return originalFileName; }
    public void setOriginalFileName(String originalFileName) { this.originalFileName = originalFileName; }

    // Геттеры и сеттеры для отслеживания создателя и модерации
    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }

    public boolean isModerated() { return moderated; }
    public void setModerated(boolean moderated) { this.moderated = moderated; }

}