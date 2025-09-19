package com.example.gamestolik.repository;
import com.example.gamestolik.model.WishlistModel;
import com.example.gamestolik.model.UserModel;
import com.example.gamestolik.model.GameModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WishlistRepository extends JpaRepository<WishlistModel, Long> {
    List<WishlistModel> findByUserId(Long userId);
    List<WishlistModel> findByUser(UserModel user);
    List<WishlistModel> findByGameId(Long gameId);
    Optional<WishlistModel> findByUserAndGame(UserModel user, GameModel game);
    void deleteByUserAndGame(UserModel user, GameModel game);
}