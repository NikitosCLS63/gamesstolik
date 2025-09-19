package com.example.gamestolik.controller;

import com.example.gamestolik.model.GameModel;
import com.example.gamestolik.service.GameService;
import com.example.gamestolik.service.ImageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.List;

@Controller
@RequestMapping("/games")
public class GameController {

    private final GameService gameService;
    private final ImageService imageService;

    @Autowired
    public GameController(GameService gameService, ImageService imageService) {
        this.gameService = gameService;
        this.imageService = imageService;
    }

    @GetMapping
    public String getAllGames(Model model) {
        List<GameModel> games = gameService.findAllGames();
        // Устанавливаем imageUrl для каждой игры
        games.forEach(game -> {
            if (game.getImageUrl() == null) {
                game.setImageUrl(imageService.getImageUrl(game.getImagePath()));
            }
        });
        model.addAttribute("games", games);
        return "games";
    }

    @PostMapping("/add")
    public String addGame(@ModelAttribute GameModel game, 
                         @RequestParam("imageFile") MultipartFile imageFile,
                         RedirectAttributes redirectAttributes) {
        try {
            // Обработка изображения
            if (!imageFile.isEmpty()) {
                if (imageService.isValidImageFile(imageFile)) {
                    String fileName = imageService.saveImage(imageFile);
                    game.setImagePath(fileName);
                    game.setImageUrl(imageService.getImageUrl(fileName));
                    game.setOriginalFileName(imageFile.getOriginalFilename());
                } else {
                    redirectAttributes.addFlashAttribute("error", "Неподдерживаемый формат файла");
                    return "redirect:/games";
                }
            }
            
            gameService.addGame(game);
            redirectAttributes.addFlashAttribute("success", "Игра успешно добавлена");
        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при сохранении изображения: " + e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при добавлении игры");
        }
        return "redirect:/games";
    }

    @PostMapping("/update/{id}")
    public String updateGame(@PathVariable Long id, 
                           @ModelAttribute GameModel game,
                           @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
                           RedirectAttributes redirectAttributes) {
        try {
            game.setId(id);
            

            GameModel existingGame = gameService.findGameById(id);
            
            // Обработка нового изображения
            if (imageFile != null && !imageFile.isEmpty()) {
                if (imageService.isValidImageFile(imageFile)) {
                    // Удаляем старое изображение
                    if (existingGame != null && existingGame.getImagePath() != null) {
                        imageService.deleteImage(existingGame.getImagePath());
                    }
                    
                    // Сохраняем новое
                    String fileName = imageService.saveImage(imageFile);
                    game.setImagePath(fileName);
                    game.setImageUrl(imageService.getImageUrl(fileName));
                    game.setOriginalFileName(imageFile.getOriginalFilename());
                } else {
                    redirectAttributes.addFlashAttribute("error", "Неподдерживаемый формат файла");
                    return "redirect:/games";
                }
            } else if (existingGame != null) {
                // Сохраняем старое изображение
                game.setImagePath(existingGame.getImagePath());
                game.setImageUrl(existingGame.getImageUrl());
                game.setOriginalFileName(existingGame.getOriginalFileName());
            }
            
            gameService.updateGame(game);
            redirectAttributes.addFlashAttribute("success", "Игра успешно обновлена");
        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при сохранении изображения: " + e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при обновлении игры");
        }
        return "redirect:/games";
    }

    @GetMapping("/delete/{id}")
    public String deleteGame(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            // Получаем игру перед удалением для удаления изображения
            GameModel game = gameService.findGameById(id);
            if (game != null && game.getImagePath() != null) {
                imageService.deleteImage(game.getImagePath());
            }
            
            gameService.deleteGame(id);
            redirectAttributes.addFlashAttribute("success", "Игра успешно удалена");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при удалении игры");
        }
        return "redirect:/games";
    }
}
