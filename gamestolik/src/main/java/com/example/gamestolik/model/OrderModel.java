package com.example.gamestolik.model;


import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "orders")
public class OrderModel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "status", length = 50)
    private String status;
    
    @Column(name = "total_price")
    private double totalPrice;
    
    @Column(name = "delivery_address", length = 1000)
    private String deliveryAddress;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private UserModel user;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    private List<OrderItemModel> items;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    private List<OrderItemModel> orderItems; // Для совместимости с шаблонами

    @OneToOne(mappedBy = "order", cascade = CascadeType.ALL)
    private PaymentModel payment;

    public OrderModel() {}
    public OrderModel(Long id, String status) {
        this.id = id;
        this.status = status;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public UserModel getUser() { return user; }
    public void setUser(UserModel user) { this.user = user; }

    public List<OrderItemModel> getItems() { return items; }
    public void setItems(List<OrderItemModel> items) { 
        this.items = items;
        this.orderItems = items; // Синхронизация
    }

    public List<OrderItemModel> getOrderItems() { return orderItems != null ? orderItems : items; }
    public void setOrderItems(List<OrderItemModel> orderItems) { 
        this.orderItems = orderItems;
        this.items = orderItems; // Синхронизация
    }

    // Методы для совместимости с шаблонами
    public LocalDateTime getOrderDate() { return createdAt; }
    public void setOrderDate(LocalDateTime orderDate) { this.createdAt = orderDate; }
    
    public double getTotalAmount() {
        if (totalPrice > 0) return totalPrice;
        if (orderItems == null || orderItems.isEmpty()) return 0.0;
        return orderItems.stream()
                .mapToDouble(item -> item.getPrice() * item.getQuantity())
                .sum();
    }
    
    public double getTotalPrice() { return totalPrice > 0 ? totalPrice : getTotalAmount(); }
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }
    
    public String getDeliveryAddress() { return deliveryAddress; }
    public void setDeliveryAddress(String deliveryAddress) { this.deliveryAddress = deliveryAddress; }

    public PaymentModel getPayment() { return payment; }
    public void setPayment(PaymentModel payment) { this.payment = payment; }

}