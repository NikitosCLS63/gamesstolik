package com.example.gamestolik.service;

import com.example.gamestolik.model.ReviewModel;
import com.example.gamestolik.repository.ReviewRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;

    @Autowired
    public ReviewServiceImpl(ReviewRepository reviewRepository) {
        this.reviewRepository = reviewRepository;
    }

    @Override
    public ReviewModel addReview(ReviewModel review) {
        return reviewRepository.save(review);
    }

    @Override
    public ReviewModel updateReview(ReviewModel review) {
        ReviewModel existing = reviewRepository.findById(review.getId())
                .orElseThrow(() -> new RuntimeException("Review not found"));
        existing.setText(review.getText());
        existing.setRating(review.getRating());
        existing.setUser(review.getUser());
        existing.setGame(review.getGame());
        return reviewRepository.save(existing);
    }

    @Override
    public List<ReviewModel> findAllReviews() {
        return reviewRepository.findAll();
    }

    @Override
    public Optional<ReviewModel> getReviewById(Long id) {
        return reviewRepository.findById(id);
    }

    @Override
    public void deleteReview(Long id) {
        reviewRepository.deleteById(id);
    }
    
    @Override
    public List<ReviewModel> findReviewsBySellerUsername(String username) {
        return reviewRepository.findBySellerUsername(username);
    }
    
    @Override
    public List<ReviewModel> findReviewsByGameIdAndSeller(Long gameId, String username) {
        return reviewRepository.findByGameId(gameId).stream()
                .filter(review -> review.getGame() != null 
                    && username.equals(review.getGame().getCreatedBy()))
                .toList();
    }
    
    @Override
    public List<ReviewModel> findReviewsByGameId(Long gameId) {
        return reviewRepository.findByGameId(gameId);
    }
    
    @Override
    public boolean hasUserReviewedGame(Long gameId, Long userId) {
        return reviewRepository.existsByGameIdAndUserId(gameId, userId);
    }
    
    @Override
    public List<ReviewModel> findReviewsByUserId(Long userId) {
        return reviewRepository.findByUserId(userId);
    }
}
