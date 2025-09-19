package com.example.gamestolik.controller;

import com.example.gamestolik.model.ReviewModel;
import com.example.gamestolik.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    @Autowired
    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping
    public String getAllReviews(Model model) {
        List<ReviewModel> reviews = reviewService.findAllReviews();
        model.addAttribute("reviews", reviews);
        return "reviews";
    }

    @PostMapping("/add")
    public String addReview(@ModelAttribute ReviewModel review) {
        reviewService.addReview(review);
        return "redirect:/reviews";
    }

    @PostMapping("/update/{id}")
    public String updateReview(@PathVariable Long id, @ModelAttribute ReviewModel review) {
        review.setId(id);
        reviewService.updateReview(review);
        return "redirect:/reviews";
    }

    @GetMapping("/delete/{id}")
    public String deleteReview(@PathVariable Long id) {
        reviewService.deleteReview(id);
        return "redirect:/reviews";
    }
}
