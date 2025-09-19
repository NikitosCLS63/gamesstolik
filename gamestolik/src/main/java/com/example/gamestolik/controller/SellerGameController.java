package com.example.gamestolik.controller;

import com.example.gamestolik.model.GameModel;
import com.example.gamestolik.model.CategoryModel;
import com.example.gamestolik.service.GameService;
import com.example.gamestolik.service.CategoryService;
import com.example.gamestolik.service.ImageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.List;

@Controller
@RequestMapping("/seller/games")
public class SellerGameController {

    private final GameService gameService;
    private final CategoryService categoryService;
    private final ImageService imageService;

    @Autowired
    public SellerGameController(GameService gameService, CategoryService categoryService, ImageService imageService) {
        this.gameService = gameService;
        this.categoryService = categoryService;
        this.imageService = imageService;
    }

    @GetMapping
    public String getSellerGames(Model model, Authentication authentication) {
        String username = authentication.getName();
        List<GameModel> games = gameService.findGamesByCreatedBy(username);
        
        // Устанавливаем imageUrl для каждой игры
        games.forEach(game -> {
            if (game.getImageUrl() == null) {
                game.setImageUrl(imageService.getImageUrl(game.getImagePath()));
            }
        });
        
        model.addAttribute("games", games);
        return "seller-games";
    }

    @GetMapping("/add")
    public String showAddGameForm(Model model) {
        List<CategoryModel> categories = categoryService.findAllCategories();
        model.addAttribute("categories", categories);
        model.addAttribute("game", new GameModel());
        return "seller-add-game";
    }

    @PostMapping("/add")
    public String addGame(@ModelAttribute GameModel game, 
                         @RequestParam("imageFile") MultipartFile imageFile,
                         Authentication authentication,
                         RedirectAttributes redirectAttributes) {
        try {
            // Проверяем обязательные поля
            if (game.getTitle() == null || game.getTitle().trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Название игры обязательно");
                return "redirect:/seller/games/add";
            }
            
            if (game.getPrice() <= 0) {
                redirectAttributes.addFlashAttribute("error", "Цена должна быть больше 0");
                return "redirect:/seller/games/add";
            }
            
            if (game.getStock() < 0) {
                redirectAttributes.addFlashAttribute("error", "Количество не может быть отрицательным");
                return "redirect:/seller/games/add";
            }
            
            // Устанавливаем создателя игры
            game.setCreatedBy(authentication.getName());
            game.setModerated(false); // Новые игры требуют модерации
            
            // Обработка изображения
            if (!imageFile.isEmpty()) {
                if (imageService.isValidImageFile(imageFile)) {
                    String fileName = imageService.saveImage(imageFile);
                    game.setImagePath(fileName);
                    game.setImageUrl(imageService.getImageUrl(fileName));
                    game.setOriginalFileName(imageFile.getOriginalFilename());
                } else {
                    redirectAttributes.addFlashAttribute("error", "Неподдерживаемый формат файла");
                    return "redirect:/seller/games";
                }
            }
            
            gameService.addGame(game);
            redirectAttributes.addFlashAttribute("success", "Игра добавлена и ожидает модерации");
        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при сохранении изображения: " + e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при добавлении игры");
        }
        return "redirect:/seller/games";
    }

    @GetMapping("/edit/{id}")
    public String showEditGameForm(@PathVariable Long id, Model model, Authentication authentication, RedirectAttributes redirectAttributes) {
        GameModel game = gameService.findGameById(id);
        
        // Проверяем, что игра принадлежит текущему продавцу
        if (game == null || !game.getCreatedBy().equals(authentication.getName())) {
            redirectAttributes.addFlashAttribute("error", "Игра не найдена или у вас нет прав на её редактирование");
            return "redirect:/seller/games";
        }
        
        List<CategoryModel> categories = categoryService.findAllCategories();
        model.addAttribute("categories", categories);
        model.addAttribute("game", game);
        return "seller-edit-game";
    }

    @PostMapping("/update/{id}")
    public String updateGame(@PathVariable Long id, 
                           @ModelAttribute GameModel game,
                           @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
                           Authentication authentication,
                           RedirectAttributes redirectAttributes) {
        try {
            // Проверяем, что игра принадлежит текущему продавцу
            GameModel existingGame = gameService.findGameById(id);
            if (existingGame == null || !existingGame.getCreatedBy().equals(authentication.getName())) {
                redirectAttributes.addFlashAttribute("error", "У вас нет прав на редактирование этой игры");
                return "redirect:/seller/games";
            }
            
            game.setId(id);
            game.setCreatedBy(authentication.getName());
            game.setModerated(false); // Обновлённые игры требуют повторной модерации
            
            // Обработка нового изображения
            if (imageFile != null && !imageFile.isEmpty()) {
                if (imageService.isValidImageFile(imageFile)) {
                    // Удаляем старое изображение
                    if (existingGame.getImagePath() != null) {
                        imageService.deleteImage(existingGame.getImagePath());
                    }
                    
                    // Сохраняем новое
                    String fileName = imageService.saveImage(imageFile);
                    game.setImagePath(fileName);
                    game.setImageUrl(imageService.getImageUrl(fileName));
                    game.setOriginalFileName(imageFile.getOriginalFilename());
                } else {
                    redirectAttributes.addFlashAttribute("error", "Неподдерживаемый формат файла");
                    return "redirect:/seller/games";
                }
            } else {
                // Сохраняем старое изображение
                game.setImagePath(existingGame.getImagePath());
                game.setImageUrl(existingGame.getImageUrl());
                game.setOriginalFileName(existingGame.getOriginalFileName());
            }
            
            gameService.updateGame(game);
            redirectAttributes.addFlashAttribute("success", "Игра обновлена и ожидает модерации");
        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при сохранении изображения: " + e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при обновлении игры");
        }
        return "redirect:/seller/games";
    }

    @GetMapping("/delete/{id}")
    public String deleteGame(@PathVariable Long id, Authentication authentication, RedirectAttributes redirectAttributes) {
        try {
            // Проверяем, что игра принадлежит текущему продавцу
            GameModel game = gameService.findGameById(id);
            if (game == null || !game.getCreatedBy().equals(authentication.getName())) {
                redirectAttributes.addFlashAttribute("error", "У вас нет прав на удаление этой игры");
                return "redirect:/seller/games";
            }
            
            // Удаляем изображение
            if (game.getImagePath() != null) {
                imageService.deleteImage(game.getImagePath());
            }
            
            gameService.deleteGame(id);
            redirectAttributes.addFlashAttribute("success", "Игра успешно удалена");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при удалении игры");
        }
        return "redirect:/seller/games";
    }
}