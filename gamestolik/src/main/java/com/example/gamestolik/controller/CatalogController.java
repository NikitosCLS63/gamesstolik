package com.example.gamestolik.controller;

import com.example.gamestolik.model.GameModel;
import com.example.gamestolik.model.CategoryModel;
import com.example.gamestolik.service.GameService;
import com.example.gamestolik.service.CategoryService;
import com.example.gamestolik.service.ImageService;
import com.example.gamestolik.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/catalog")
public class CatalogController {

    private final GameService gameService;
    private final CategoryService categoryService;
    private final ImageService imageService;
    private final ReviewService reviewService;

    @Autowired
    public CatalogController(GameService gameService, CategoryService categoryService, ImageService imageService, ReviewService reviewService) {
        this.gameService = gameService;
        this.categoryService = categoryService;
        this.imageService = imageService;
        this.reviewService = reviewService;
    }

    @GetMapping
    public String catalog(Model model, 
                         @RequestParam(value = "category", required = false) Long categoryId,
                         @RequestParam(value = "search", required = false) String searchTerm) {
        
        List<GameModel> games;
        
        if (categoryId != null) {
            // Получаем все игры категории и фильтруем только модерированные
            games = gameService.findByCategoryId(categoryId).stream()
                    .filter(GameModel::isModerated)
                    .toList();
        } else {

            games = gameService.findGamesByModerated(true);
        }
        
        // Фильтрация по поисковому запросу
        if (searchTerm != null && !searchTerm.trim().isEmpty()) {
            games = games.stream()
                    .filter(game -> game.getTitle().toLowerCase().contains(searchTerm.toLowerCase()) ||
                                   (game.getDescription() != null && game.getDescription().toLowerCase().contains(searchTerm.toLowerCase())) ||
                                   (game.getGenre() != null && game.getGenre().toLowerCase().contains(searchTerm.toLowerCase())))
                    .toList();
        }
        
        // Устанавливаем imageUrl для каждой игры
        games.forEach(game -> {
            if (game.getImageUrl() == null) {
                game.setImageUrl(imageService.getImageUrl(game.getImagePath()));
            }
        });
        
        // Получаем только модерированные категории для фильтра
        List<CategoryModel> categories = categoryService.findCategoriesByModerated(true);
        
        model.addAttribute("games", games);
        model.addAttribute("categories", categories);
        model.addAttribute("selectedCategory", categoryId);
        model.addAttribute("searchTerm", searchTerm);
        
        return "catalog";
    }
    
    @GetMapping("/game/{id}")
    public String gameDetails(@PathVariable Long id, Model model) {
        GameModel game = gameService.findGameById(id);
        if (game == null || !game.isModerated()) {
            // Если игра не найдена или не модерирована
            return "redirect:/catalog";
        }
        
        // Устанавливаем imageUrl
        if (game.getImageUrl() == null) {
            game.setImageUrl(imageService.getImageUrl(game.getImagePath()));
        }
        

        game.setReviews(reviewService.findReviewsByGameId(id));
        
        model.addAttribute("game", game);
        return "game-details";
    }
}