package com.example.gamestolik.controller;

import com.example.gamestolik.model.GameModel;
import com.example.gamestolik.model.CategoryModel;
import com.example.gamestolik.service.GameService;
import com.example.gamestolik.service.CategoryService;
import com.example.gamestolik.service.ImageService;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/moderate")
public class AdminModerationController {

    private static final Logger logger = LoggerFactory.getLogger(AdminModerationController.class);
    
    private final GameService gameService;
    private final CategoryService categoryService;
    private final ImageService imageService;

    @Autowired
    public AdminModerationController(GameService gameService, CategoryService categoryService, ImageService imageService) {
        this.gameService = gameService;
        this.categoryService = categoryService;
        this.imageService = imageService;
    }

    @GetMapping
    public String showModerationPanel(Model model) {
        List<GameModel> pendingGames = gameService.findGamesByModerated(false);
        List<CategoryModel> pendingCategories = categoryService.findCategoriesByModerated(false);
        
        // Устанавливаем imageUrl для игр
        pendingGames.forEach(game -> {
            if (game.getImageUrl() == null) {
                game.setImageUrl(imageService.getImageUrl(game.getImagePath()));
            }
        });
        
        model.addAttribute("pendingGames", pendingGames);
        model.addAttribute("pendingCategories", pendingCategories);
        return "admin-moderation";
    }

    @PostMapping("/games/approve/{id}")
    @Transactional
    public String approveGame(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        logger.info("Попытка одобрения игры с ID: {}", id);
        try {
            GameModel game = gameService.findGameById(id);
            if (game != null) {
                logger.info("Найдена игра '{}'. Текущий статус модерации: {}", game.getTitle(), game.isModerated());
                game.setModerated(true);
                GameModel updatedGame = gameService.updateGame(game);
                logger.info("Игра '{}' обновлена. Новый статус модерации: {}", updatedGame.getTitle(), updatedGame.isModerated());
                redirectAttributes.addFlashAttribute("success", "Игра одобрена");
            } else {
                logger.warn("Игра с ID {} не найдена", id);
                redirectAttributes.addFlashAttribute("error", "Игра не найдена");
            }
        } catch (Exception e) {
            logger.error("Ошибка при одобрении игры с ID {}: {}", id, e.getMessage(), e);
            redirectAttributes.addFlashAttribute("error", "Ошибка при одобрении игры");
        }
        return "redirect:/admin/moderate";
    }

    @PostMapping("/games/reject/{id}")
    public String rejectGame(@PathVariable Long id, 
                           @RequestParam(value = "reason", required = false) String reason,
                           RedirectAttributes redirectAttributes) {
        try {
            GameModel game = gameService.findGameById(id);
            if (game != null) {
                // Удаляем изображение
                if (game.getImagePath() != null) {
                    imageService.deleteImage(game.getImagePath());
                }
                gameService.deleteGame(id);
                redirectAttributes.addFlashAttribute("success", "Игра отклонена и удалена" + 
                    (reason != null && !reason.isEmpty() ? ". Причина: " + reason : ""));
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при отклонении игры");
        }
        return "redirect:/admin/moderate";
    }

    @PostMapping("/categories/approve/{id}")
    public String approveCategory(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            CategoryModel category = categoryService.findCategoryById(id);
            if (category != null) {
                category.setModerated(true);
                categoryService.updateCategory(category);
                redirectAttributes.addFlashAttribute("success", "Категория одобрена");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при одобрении категории");
        }
        return "redirect:/admin/moderate";
    }

    @PostMapping("/categories/reject/{id}")
    public String rejectCategory(@PathVariable Long id, 
                               @RequestParam(value = "reason", required = false) String reason,
                               RedirectAttributes redirectAttributes) {
        try {
            CategoryModel category = categoryService.findCategoryById(id);
            if (category != null) {
                categoryService.deleteCategory(id);
                redirectAttributes.addFlashAttribute("success", "Категория отклонена и удалена" + 
                    (reason != null && !reason.isEmpty() ? ". Причина: " + reason : ""));
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при отклонении категории");
        }
        return "redirect:/admin/moderate";
    }
}