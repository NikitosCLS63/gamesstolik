package com.example.gamestolik.model;

import com.example.gamestolik.model.OrderModel;
import com.example.gamestolik.model.ReviewModel;
import com.example.gamestolik.model.RoleEnum;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "users")
public class UserModel implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Имя обязательно")
    private String name;

    @Email(message = "Некорректный email")
    @Column(unique = true, nullable = false)
    private String email;

    @Size(min = 6, message = "Пароль должен быть минимум 6 символов")
    private String password;

    @Enumerated(EnumType.STRING)
    private RoleEnum role;

    @OneToMany(mappedBy = "user")
    private List<OrderModel> orders;

    @OneToMany(mappedBy = "user")
    private List<ReviewModel> reviews;

    public UserModel() {}

    // --- Реализация UserDetails ---
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.singleton(role); // RoleEnum должен реализовывать GrantedAuthority
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() { return true; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }

    @Override
    public boolean isEnabled() { return true; }

    // --- Геттеры и сеттеры для всех полей ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    @Override
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public RoleEnum getRole() { return role; }
    public void setRole(RoleEnum role) { this.role = role; }
    public List<OrderModel> getOrders() { return orders; }
    public void setOrders(List<OrderModel> orders) { this.orders = orders; }
    public List<ReviewModel> getReviews() { return reviews; }
    public void setReviews(List<ReviewModel> reviews) { this.reviews = reviews; }
}
