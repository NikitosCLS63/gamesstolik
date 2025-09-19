package com.example.gamestolik.service;
import com.example.gamestolik.model.GameModel;
import com.example.gamestolik.repository.GameRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

@Service
public class GameServiceImpl implements GameService {
    
    private static final Logger logger = LoggerFactory.getLogger(GameServiceImpl.class);
    private final GameRepository gameRepository;

    @Autowired
    public GameServiceImpl(GameRepository gameRepository) {
        this.gameRepository = gameRepository;
    }

    @Override
    public GameModel addGame(GameModel game) {
        logger.info("Начало сохранения игры: {}", game.getTitle());
        logger.debug("Данные игры: title={}, genre={}, price={}, description length={}, createdBy={}", 
                    game.getTitle(), game.getGenre(), game.getPrice(), 
                    game.getDescription() != null ? game.getDescription().length() : 0, 
                    game.getCreatedBy());
        
        try {
            GameModel savedGame = gameRepository.save(game);
            logger.info("Игра успешно сохранена с ID: {}", savedGame.getId());
            return savedGame;
        } catch (Exception e) {
            logger.error("Ошибка при сохранении игры: {}", e.getMessage(), e);
            throw e;
        }
    }

    @Override
    @Transactional
    public GameModel updateGame(GameModel game) {
        logger.info("Обновление игры с ID: {}", game.getId());
        
        GameModel existing = gameRepository.findById(game.getId())
                .orElseThrow(() -> {
                    logger.error("Игра с ID {} не найдена", game.getId());
                    return new RuntimeException("Game not found");
                });
                
        logger.debug("Текущие данные: title={}, moderated={}", existing.getTitle(), existing.isModerated());
        
        existing.setTitle(game.getTitle());
        existing.setGenre(game.getGenre());
        existing.setPrice(game.getPrice());
        existing.setStock(game.getStock());
        existing.setCategory(game.getCategory());
        existing.setDescription(game.getDescription());
        // Обновляем поля изображений
        existing.setImagePath(game.getImagePath());
        existing.setImageUrl(game.getImageUrl());
        existing.setOriginalFileName(game.getOriginalFileName());
        // Обновляем поля отслеживания
        existing.setCreatedBy(game.getCreatedBy());
        existing.setModerated(game.isModerated());
        
        logger.debug("Новые данные: title={}, moderated={}", existing.getTitle(), existing.isModerated());
        
        try {
            GameModel savedGame = gameRepository.save(existing);
            logger.info("Игра успешно обновлена: title={}, moderated={}", savedGame.getTitle(), savedGame.isModerated());
            return savedGame;
        } catch (Exception e) {
            logger.error("Ошибка при сохранении игры: {}", e.getMessage(), e);
            throw e;
        }
    }

    @Override
    public List<GameModel> findAllGames() {
        return gameRepository.findAll();
    }

    @Override
    public Optional<GameModel> getGameById(Long id) {
        return gameRepository.findById(id);
    }

    @Override
    public GameModel findGameById(Long id) {
        return gameRepository.findById(id).orElse(null);
    }

    @Override
    public void deleteGame(Long id) {
        gameRepository.deleteById(id);
    }

    @Override
    public List<GameModel> findByCategoryId(Long categoryId) {
        return gameRepository.findByCategoryId(categoryId);
    }

    @Override
    public List<GameModel> findGamesByCreatedBy(String username) {
        return gameRepository.findByCreatedBy(username);
    }

    @Override
    public List<GameModel> findGamesByModerated(boolean moderated) {
        return gameRepository.findByModerated(moderated);
    }
}
