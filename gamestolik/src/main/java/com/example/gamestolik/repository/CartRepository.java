package com.example.gamestolik.repository;

import com.example.gamestolik.model.CartModel;
import com.example.gamestolik.model.UserModel;
import com.example.gamestolik.model.GameModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CartRepository extends JpaRepository<CartModel, Long> {
    
    List<CartModel> findByUser(UserModel user);
    
    Optional<CartModel> findByUserAndGame(UserModel user, GameModel game);
    
    void deleteByUser(UserModel user);
    
    void deleteByUserAndGame(UserModel user, GameModel game);
}