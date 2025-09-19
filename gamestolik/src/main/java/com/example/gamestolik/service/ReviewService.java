package com.example.gamestolik.service;

import com.example.gamestolik.model.ReviewModel;

import java.util.List;
import java.util.Optional;

public interface ReviewService {
    ReviewModel addReview(ReviewModel review);
    ReviewModel updateReview(ReviewModel review);
    List<ReviewModel> findAllReviews();
    Optional<ReviewModel> getReviewById(Long id);
    void deleteReview(Long id);
    

    List<ReviewModel> findReviewsByGameId(Long gameId);
    boolean hasUserReviewedGame(Long gameId, Long userId);
    

    List<ReviewModel> findReviewsBySellerUsername(String username);
    List<ReviewModel> findReviewsByGameIdAndSeller(Long gameId, String username);
    

    List<ReviewModel> findReviewsByUserId(Long userId);
}
