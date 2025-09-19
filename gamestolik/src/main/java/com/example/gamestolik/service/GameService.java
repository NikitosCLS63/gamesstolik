package com.example.gamestolik.service;
import com.example.gamestolik.model.GameModel;

import java.util.List;
import java.util.Optional;

public interface GameService {
    GameModel addGame(GameModel game);
    GameModel updateGame(GameModel game);
    List<GameModel> findAllGames();
    Optional<GameModel> getGameById(Long id);
    GameModel findGameById(Long id);
    void deleteGame(Long id);
    List<GameModel> findByCategoryId(Long categoryId);
    

    List<GameModel> findGamesByCreatedBy(String username);
    List<GameModel> findGamesByModerated(boolean moderated);
}
