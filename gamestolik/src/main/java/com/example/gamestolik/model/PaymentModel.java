package com.example.gamestolik.model;

import jakarta.persistence.*;

@Entity
@Table(name = "payments")
public class PaymentModel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String method;

    private double amount;

    private String status;

    @OneToOne
    @JoinColumn(name = "order_id")
    private OrderModel order;

    public PaymentModel() {}
    public PaymentModel(Long id, String method, double amount, String status) {
        this.id = id;
        this.method = method;
        this.amount = amount;
        this.status = status;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public OrderModel getOrder() { return order; }
    public void setOrder(OrderModel order) { this.order = order; }

}
