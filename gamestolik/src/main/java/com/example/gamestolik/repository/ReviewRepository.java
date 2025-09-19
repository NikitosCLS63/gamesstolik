package com.example.gamestolik.repository;
import com.example.gamestolik.model.ReviewModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends JpaRepository<ReviewModel, Long> {
    
    // Найти отзывы по игре
    List<ReviewModel> findByGameId(Long gameId);
    
    // Найти отзывы пользователя
    List<ReviewModel> findByUserId(Long userId);
    
    // Найти отзывы по играм определенного продавца
    @Query("SELECT r FROM ReviewModel r WHERE r.game.createdBy = :sellerUsername")
    List<ReviewModel> findBySellerUsername(@Param("sellerUsername") String sellerUsername);
    
    // Проверить, оставлял ли пользователь отзыв на игру
    boolean existsByGameIdAndUserId(Long gameId, Long userId);
    
    // Найти отзыв пользователя на конкретную игру
    Optional<ReviewModel> findByGameIdAndUserId(Long gameId, Long userId);
}
