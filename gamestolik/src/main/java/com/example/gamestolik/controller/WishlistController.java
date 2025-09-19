package com.example.gamestolik.controller;

import com.example.gamestolik.model.WishlistModel;
import com.example.gamestolik.model.UserModel;
import com.example.gamestolik.model.GameModel;
import com.example.gamestolik.service.WishlistService;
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
@RequestMapping("/wishlist")
public class WishlistController {

    private final WishlistService wishlistService;
    private final GameService gameService;
    private final UserService userService;

    @Autowired
    public WishlistController(WishlistService wishlistService, GameService gameService, UserService userService) {
        this.wishlistService = wishlistService;
        this.gameService = gameService;
        this.userService = userService;
    }


    @GetMapping
    public String getAllWishlists(Model model) {
        return "wishlist";
    }
    
    // Личные списки желаний покупателя
    @GetMapping("/my")
    public String getMyWishlist(Model model, Authentication authentication) {
        try {
            String userEmail = authentication.getName();
            Optional<UserModel> userOpt = userService.getUserByEmail(userEmail);
            
            if (userOpt.isPresent()) {
                UserModel user = userOpt.get();
                List<WishlistModel> wishlistItems = wishlistService.findByUser(user);
                
                model.addAttribute("username", user.getName());
                model.addAttribute("wishlistItems", wishlistItems);
                model.addAttribute("isEmpty", wishlistItems.isEmpty());
            }
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Ошибка при загрузке избранного: " + e.getMessage());
        }
        
        return "my-wishlist";
    }

    @GetMapping("/{userId}")
    public String getWishlist(@PathVariable Long userId, Model model) {
        List<WishlistModel> wishlist = wishlistService.findByUserId(userId);
        model.addAttribute("wishlist", wishlist);
        return "wishlist";
    }

    @PostMapping("/add")
    public String addToWishlist(@ModelAttribute WishlistModel wishlist) {
        wishlistService.addWishlistItem(wishlist);
        return "redirect:/wishlist/" + wishlist.getUser().getId();
    }

    @GetMapping("/add/{gameId}")
    public String addToWishlist(@PathVariable Long gameId,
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
            
            if (game != null) {
                if (wishlistService.isInWishlist(user, game)) {
                    redirectAttributes.addFlashAttribute("errorMessage", 
                        "⚠️ Игра \"" + game.getTitle() + "\" уже в списке желаний!");
                } else {
                    wishlistService.addToWishlist(user, game);
                    redirectAttributes.addFlashAttribute("successMessage", 
                        "❤️ Игра \"" + game.getTitle() + "\" добавлена в список желаний!");
                }
            } else {
                redirectAttributes.addFlashAttribute("errorMessage", 
                    "❌ Игра не найдена.");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "❌ Ошибка при добавлении в избранное: " + e.getMessage());
        }
        return "redirect:/catalog";
    }
    
    @GetMapping("/remove/{gameId}")
    public String removeFromWishlist(@PathVariable Long gameId,
                                    Authentication authentication,
                                    RedirectAttributes redirectAttributes) {
        try {
            String userEmail = authentication.getName();
            Optional<UserModel> userOpt = userService.getUserByEmail(userEmail);
            
            if (userOpt.isPresent()) {
                UserModel user = userOpt.get();
                GameModel game = gameService.findGameById(gameId);
                
                if (game != null) {
                    wishlistService.removeFromWishlist(user, game);
                    redirectAttributes.addFlashAttribute("successMessage", 
                        "🗑️ Игра \"" + game.getTitle() + "\" удалена из списка желаний!");
                }
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "❌ Ошибка при удалении: " + e.getMessage());
        }
        return "redirect:/wishlist/my";
    }
}
