package com.example.gamestolik.controller;

import com.example.gamestolik.service.GameService;
import com.example.gamestolik.service.CartService;
import com.example.gamestolik.service.UserService;
import com.example.gamestolik.model.CartModel;
import com.example.gamestolik.model.UserModel;
import com.example.gamestolik.model.GameModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/cart")
public class CartController {

    private final GameService gameService;
    private final CartService cartService;
    private final UserService userService;

    @Autowired
    public CartController(GameService gameService, CartService cartService, UserService userService) {
        this.gameService = gameService;
        this.cartService = cartService;
        this.userService = userService;
    }

    @GetMapping
    public String cart(Model model, Authentication authentication) {
        try {
            String userEmail = authentication.getName();
            Optional<UserModel> userOpt = userService.getUserByEmail(userEmail);
            
            if (userOpt.isPresent()) {
                UserModel user = userOpt.get();
                List<CartModel> cartItems = cartService.getCartItems(user);
                double cartTotal = cartService.getCartTotal(user);
                int itemCount = cartService.getCartItemCount(user);
                
                model.addAttribute("username", user.getName());
                model.addAttribute("cartItems", cartItems);
                model.addAttribute("cartTotal", cartTotal);
                model.addAttribute("itemCount", itemCount);
                model.addAttribute("isEmpty", cartItems.isEmpty());
            }
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Ошибка при загрузке корзины: " + e.getMessage());
        }
        
        return "cart";
    }

    @GetMapping("/add/{gameId}")
    public String addToCart(@PathVariable Long gameId, 
                           Authentication authentication,
                           RedirectAttributes redirectAttributes) {
        try {
            String userEmail = authentication.getName();
            Optional<UserModel> userOpt = userService.getUserByEmail(userEmail);
            
            if (userOpt.isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage", "❌ Пользователь не найден.");
                return "redirect:/catalog";
            }
            
            UserModel user = userOpt.get();
            GameModel game = gameService.findGameById(gameId);
            
            if (game != null && game.getStock() > 0) {
                // Проверяем, сколько уже в корзине
                List<CartModel> existingItems = cartService.getCartItems(user);
                int alreadyInCart = existingItems.stream()
                    .filter(item -> item.getGame().getId().equals(gameId))
                    .mapToInt(CartModel::getQuantity)
                    .sum();
                
                if (alreadyInCart < game.getStock()) {
                    cartService.addToCart(user, game, 1);
                    redirectAttributes.addFlashAttribute("successMessage", 
                        "🛒 Товар \"" + game.getTitle() + "\" успешно добавлен в корзину!");
                } else {
                    redirectAttributes.addFlashAttribute("errorMessage", 
                        "❌ Невозможно добавить больше товаров. В наличии: " + game.getStock() + " шт.");
                }
            } else {
                redirectAttributes.addFlashAttribute("errorMessage", 
                    "❌ Товар недоступен или отсутствует на складе.");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "❌ Ошибка при добавлении товара в корзину: " + e.getMessage());
        }
        return "redirect:/catalog";
    }
    
    @PostMapping("/update/{gameId}")
    public String updateCartItem(@PathVariable Long gameId,
                                @RequestParam int quantity,
                                Authentication authentication,
                                RedirectAttributes redirectAttributes) {
        try {
            String userEmail = authentication.getName();
            Optional<UserModel> userOpt = userService.getUserByEmail(userEmail);
            
            if (userOpt.isPresent()) {
                UserModel user = userOpt.get();
                GameModel game = gameService.findGameById(gameId);
                
                if (game != null) {
                    // Проверяем, не превышает ли количество доступный остаток
                    if (quantity > game.getStock()) {
                        redirectAttributes.addFlashAttribute("errorMessage", 
                            "❌ Недостаточно товара на складе. Доступно: " + game.getStock() + " шт.");
                    } else {
                        cartService.updateQuantity(user, game, quantity);
                        redirectAttributes.addFlashAttribute("successMessage", "✅ Количество обновлено!");
                    }
                }
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "❌ Ошибка при обновлении: " + e.getMessage());
        }
        return "redirect:/cart";
    }
    
    @GetMapping("/remove/{gameId}")
    public String removeFromCart(@PathVariable Long gameId,
                                Authentication authentication,
                                RedirectAttributes redirectAttributes) {
        try {
            String userEmail = authentication.getName();
            Optional<UserModel> userOpt = userService.getUserByEmail(userEmail);
            
            if (userOpt.isPresent()) {
                UserModel user = userOpt.get();
                GameModel game = gameService.findGameById(gameId);
                
                if (game != null) {
                    cartService.removeFromCart(user, game);
                    redirectAttributes.addFlashAttribute("successMessage", 
                        "🗑️ Товар \"" + game.getTitle() + "\" удален из корзины!");
                }
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "❌ Ошибка при удалении: " + e.getMessage());
        }
        return "redirect:/cart";
    }
    
    @GetMapping("/clear")
    public String clearCart(Authentication authentication,
                           RedirectAttributes redirectAttributes) {
        try {
            String userEmail = authentication.getName();
            Optional<UserModel> userOpt = userService.getUserByEmail(userEmail);
            
            if (userOpt.isPresent()) {
                UserModel user = userOpt.get();
                cartService.clearCart(user);
                redirectAttributes.addFlashAttribute("successMessage", "🧹 Корзина очищена!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "❌ Ошибка при очистке корзины: " + e.getMessage());
        }
        return "redirect:/cart";
    }
}