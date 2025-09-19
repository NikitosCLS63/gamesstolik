package com.example.gamestolik.controller;

import com.example.gamestolik.model.ReviewModel;
import com.example.gamestolik.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/seller/reviews")
public class SellerReviewController {

    private final ReviewService reviewService;

    @Autowired
    public SellerReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    // Показать все отзывы на товары продавца
    @GetMapping
    public String getMyProductReviews(Model model, Authentication authentication) {
        String sellerUsername = authentication.getName();
        List<ReviewModel> reviews = reviewService.findReviewsBySellerUsername(sellerUsername);
        
        model.addAttribute("reviews", reviews);
        model.addAttribute("sellerUsername", sellerUsername);
        return "seller-reviews";
    }

    // Показать отзывы на конкретную игру продавца
    @GetMapping("/game/{gameId}")
    public String getGameReviews(@PathVariable Long gameId, Model model, Authentication authentication) {
        String sellerUsername = authentication.getName();
        List<ReviewModel> reviews = reviewService.findReviewsByGameIdAndSeller(gameId, sellerUsername);
        
        model.addAttribute("reviews", reviews);
        model.addAttribute("gameId", gameId);
        model.addAttribute("sellerUsername", sellerUsername);
        return "seller-game-reviews";
    }
}