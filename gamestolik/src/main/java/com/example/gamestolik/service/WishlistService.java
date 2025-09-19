package com.example.gamestolik.service;
import com.example.gamestolik.model.WishlistModel;
import com.example.gamestolik.model.UserModel;
import com.example.gamestolik.model.GameModel;

import java.util.List;
import java.util.Optional;

public interface WishlistService {
    WishlistModel addWishlistItem(WishlistModel wishlist);
    WishlistModel addToWishlist(UserModel user, GameModel game);
    void removeFromWishlist(UserModel user, GameModel game);
    void deleteWishlistItem(Long id);
    List<WishlistModel> findAllWishlistItems();
    List<WishlistModel> findByUser(UserModel user);
    Optional<WishlistModel> getWishlistItemById(Long id);
    List<WishlistModel> findByUserId(Long userId);
    boolean isInWishlist(UserModel user, GameModel game);
}