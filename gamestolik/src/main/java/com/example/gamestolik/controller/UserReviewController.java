package com.example.gamestolik.controller;

import com.example.gamestolik.model.ReviewModel;
import com.example.gamestolik.model.GameModel;
import com.example.gamestolik.model.UserModel;
import com.example.gamestolik.service.ReviewService;
import com.example.gamestolik.service.GameService;
import com.example.gamestolik.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/reviews/my")
public class UserReviewController {

    private final ReviewService reviewService;
    private final GameService gameService;
    private final UserService userService;

    @Autowired
    public UserReviewController(ReviewService reviewService, GameService gameService, UserService userService) {
        this.reviewService = reviewService;
        this.gameService = gameService;
        this.userService = userService;
    }

    // Показать форму для добавления отзыва
    @GetMapping("/add/{gameId}")
    public String showAddReviewForm(@PathVariable Long gameId, Model model, Authentication authentication) {
        GameModel game = gameService.findGameById(gameId);
        if (game == null) {
            return "redirect:/catalog";
        }
        
        String userEmail = authentication.getName();
        Optional<UserModel> userOpt = userService.getUserByEmail(userEmail);
        if (userOpt.isEmpty()) {
            return "redirect:/catalog";
        }
        
        UserModel user = userOpt.get();
        
        // Проверить, не оставлял ли пользователь уже отзыв
        if (reviewService.hasUserReviewedGame(gameId, user.getId())) {
            model.addAttribute("errorMessage", "Вы уже оставили отзыв на эту игру");
            return "redirect:/catalog/game/" + gameId;
        }
        
        model.addAttribute("game", game);
        model.addAttribute("review", new ReviewModel());
        return "add-review";
    }

    // Добавить отзыв
    @PostMapping("/add/{gameId}")
    public String addReview(@PathVariable Long gameId,
                           @ModelAttribute ReviewModel review,
                           Authentication authentication,
                           RedirectAttributes redirectAttributes) {
        try {
            GameModel game = gameService.findGameById(gameId);
            if (game == null) {
                redirectAttributes.addFlashAttribute("errorMessage", "Игра не найдена");
                return "redirect:/catalog";
            }
            
            String userEmail = authentication.getName();
            Optional<UserModel> userOpt = userService.getUserByEmail(userEmail);
            if (userOpt.isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage", "Пользователь не найден");
                return "redirect:/catalog";
            }
            
            UserModel user = userOpt.get();
            
            // Проверить, не оставлял ли пользователь уже отзыв
            if (reviewService.hasUserReviewedGame(gameId, user.getId())) {
                redirectAttributes.addFlashAttribute("errorMessage", "Вы уже оставили отзыв на эту игру");
                return "redirect:/catalog/game/" + gameId;
            }
            
            // Настроить отзыв
            review.setGame(game);
            review.setUser(user);
            
            reviewService.addReview(review);
            
            redirectAttributes.addFlashAttribute("successMessage", "Отзыв успешно добавлен!");
            return "redirect:/catalog/game/" + gameId;
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка при добавлении отзыва: " + e.getMessage());
            return "redirect:/catalog/game/" + gameId;
        }
    }

    // Показать все отзывы пользователя
    @GetMapping
    public String getMyReviews(Model model, Authentication authentication) {
        String userEmail = authentication.getName();
        Optional<UserModel> userOpt = userService.getUserByEmail(userEmail);
        
        if (userOpt.isPresent()) {
            UserModel user = userOpt.get();
            List<ReviewModel> myReviews = reviewService.findReviewsByUserId(user.getId());
            model.addAttribute("reviews", myReviews);
        }
        
        return "my-reviews";
    }
}