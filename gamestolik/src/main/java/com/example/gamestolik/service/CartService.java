package com.example.gamestolik.service;

import com.example.gamestolik.model.CartModel;
import com.example.gamestolik.model.UserModel;
import com.example.gamestolik.model.GameModel;

import java.util.List;

public interface CartService {
    
    CartModel addToCart(UserModel user, GameModel game, int quantity);
    
    void removeFromCart(UserModel user, GameModel game);
    
    void updateQuantity(UserModel user, GameModel game, int quantity);
    
    List<CartModel> getCartItems(UserModel user);
    
    void clearCart(UserModel user);
    
    double getCartTotal(UserModel user);
    
    int getCartItemCount(UserModel user);
}