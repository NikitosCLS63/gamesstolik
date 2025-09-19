package com.example.gamestolik.repository;
import com.example.gamestolik.model.GameModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface GameRepository extends JpaRepository<GameModel, Long> {
    
    // Поиск игр по создателю
    List<GameModel> findByCreatedBy(String createdBy);
    
    // Поиск игр по статусу модерации
    List<GameModel> findByModerated(boolean moderated);
    
    // Поиск игр по категории
    List<GameModel> findByCategoryId(Long categoryId);
    
    // Поиск модерированных игр (для покупателей)
    @Query("SELECT g FROM GameModel g WHERE g.moderated = true")
    List<GameModel> findModeratedGames();
    
    // Поиск игр по создателю и статусу модерации
    List<GameModel> findByCreatedByAndModerated(String createdBy, boolean moderated);
}
