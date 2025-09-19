package com.example.gamestolik.service;

import com.example.gamestolik.model.CartModel;
import com.example.gamestolik.model.UserModel;
import com.example.gamestolik.model.GameModel;
import com.example.gamestolik.repository.CartRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CartServiceImpl implements CartService {
    
    private final CartRepository cartRepository;
    
    @Autowired
    public CartServiceImpl(CartRepository cartRepository) {
        this.cartRepository = cartRepository;
    }
    
    @Override
    public CartModel addToCart(UserModel user, GameModel game, int quantity) {

        Optional<CartModel> existingItem = cartRepository.findByUserAndGame(user, game);
        
        if (existingItem.isPresent()) {

            CartModel cartItem = existingItem.get();
            cartItem.setQuantity(cartItem.getQuantity() + quantity);
            return cartRepository.save(cartItem);
        } else {

            CartModel newItem = new CartModel(user, game, quantity);
            return cartRepository.save(newItem);
        }
    }
    
    @Override
    public void removeFromCart(UserModel user, GameModel game) {
        cartRepository.deleteByUserAndGame(user, game);
    }
    
    @Override
    public void updateQuantity(UserModel user, GameModel game, int quantity) {
        Optional<CartModel> cartItem = cartRepository.findByUserAndGame(user, game);
        if (cartItem.isPresent()) {
            if (quantity <= 0) {
                removeFromCart(user, game);
            } else {
                CartModel item = cartItem.get();
                item.setQuantity(quantity);
                cartRepository.save(item);
            }
        }
    }
    
    @Override
    public List<CartModel> getCartItems(UserModel user) {
        return cartRepository.findByUser(user);
    }
    
    @Override
    public void clearCart(UserModel user) {
        cartRepository.deleteByUser(user);
    }
    
    @Override
    public double getCartTotal(UserModel user) {
        List<CartModel> items = getCartItems(user);
        return items.stream()
                .mapToDouble(CartModel::getTotalPrice)
                .sum();
    }
    
    @Override
    public int getCartItemCount(UserModel user) {
        List<CartModel> items = getCartItems(user);
        return items.stream()
                .mapToInt(CartModel::getQuantity)
                .sum();
    }
}