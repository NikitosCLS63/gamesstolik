package com.example.gamestolik.service;

import com.example.gamestolik.model.WishlistModel;
import com.example.gamestolik.model.UserModel;
import com.example.gamestolik.model.GameModel;
import com.example.gamestolik.repository.WishlistRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class WishlistServiceImpl implements WishlistService {

    private final WishlistRepository wishlistRepository;

    @Autowired
    public WishlistServiceImpl(WishlistRepository wishlistRepository) {
        this.wishlistRepository = wishlistRepository;
    }

    @Override
    public WishlistModel addWishlistItem(WishlistModel wishlist) {
        return wishlistRepository.save(wishlist);
    }
    
    @Override
    public WishlistModel addToWishlist(UserModel user, GameModel game) {

        Optional<WishlistModel> existing = wishlistRepository.findByUserAndGame(user, game);
        if (existing.isPresent()) {
            return existing.get();
        }
        

        WishlistModel wishlistItem = new WishlistModel(user, game);
        return wishlistRepository.save(wishlistItem);
    }
    
    @Override
    public void removeFromWishlist(UserModel user, GameModel game) {
        wishlistRepository.deleteByUserAndGame(user, game);
    }
    
    @Override
    public List<WishlistModel> findByUser(UserModel user) {
        return wishlistRepository.findByUser(user);
    }
    
    @Override
    public boolean isInWishlist(UserModel user, GameModel game) {
        return wishlistRepository.findByUserAndGame(user, game).isPresent();
    }

    @Override
    public void deleteWishlistItem(Long id) {
        wishlistRepository.deleteById(id);
    }

    @Override
    public List<WishlistModel> findAllWishlistItems() {
        return wishlistRepository.findAll();
    }

    @Override
    public Optional<WishlistModel> getWishlistItemById(Long id) {
        return wishlistRepository.findById(id);
    }

    @Override
    public List<WishlistModel> findByUserId(Long userId) {
        return wishlistRepository.findByUserId(userId);
    }
}