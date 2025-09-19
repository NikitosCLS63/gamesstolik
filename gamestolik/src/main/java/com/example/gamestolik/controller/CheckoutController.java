package com.example.gamestolik.controller;

import com.example.gamestolik.model.*;
import com.example.gamestolik.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/checkout")
public class CheckoutController {

    private final CartService cartService;
    private final UserService userService;
    private final OrderService orderService;
    private final PaymentService paymentService;
    private final GameService gameService;

    @Autowired
    public CheckoutController(CartService cartService, UserService userService, 
                             OrderService orderService, PaymentService paymentService,
                             GameService gameService) {
        this.cartService = cartService;
        this.userService = userService;
        this.orderService = orderService;
        this.paymentService = paymentService;
        this.gameService = gameService;
    }

    @GetMapping
    public String checkoutForm(Model model, Authentication authentication) {
        try {
            String userEmail = authentication.getName();
            Optional<UserModel> userOpt = userService.getUserByEmail(userEmail);
            
            if (userOpt.isPresent()) {
                UserModel user = userOpt.get();
                List<CartModel> cartItems = cartService.getCartItems(user);
                double cartTotal = cartService.getCartTotal(user);
                
                if (cartItems.isEmpty()) {
                    return "redirect:/cart";
                }
                
                model.addAttribute("user", user);
                model.addAttribute("cartItems", cartItems);
                model.addAttribute("cartTotal", cartTotal);
            }
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Ошибка при загрузке данных для оформления заказа");
        }
        
        return "checkout";
    }

    @PostMapping
    public String processCheckout(@RequestParam String deliveryAddress,
                                 @RequestParam String paymentMethod,
                                 Authentication authentication,
                                 RedirectAttributes redirectAttributes) {
        try {
            String userEmail = authentication.getName();
            Optional<UserModel> userOpt = userService.getUserByEmail(userEmail);
            
            if (userOpt.isPresent()) {
                UserModel user = userOpt.get();
                List<CartModel> cartItems = cartService.getCartItems(user);
                double cartTotal = cartService.getCartTotal(user);
                
                if (cartItems.isEmpty()) {
                    redirectAttributes.addFlashAttribute("errorMessage", "Корзина пуста");
                    return "redirect:/cart";
                }
                
                // Создаем заказ
                OrderModel order = new OrderModel();
                order.setUser(user);
                order.setOrderDate(LocalDateTime.now());
                order.setTotalPrice(cartTotal);
                order.setStatus("PENDING");
                order.setDeliveryAddress(deliveryAddress);
                
                OrderModel savedOrder = orderService.addOrder(order);
                
                // УМЕНЬШАЕМ КОЛИЧЕСТВО НА СКЛАДЕ
                for (CartModel cartItem : cartItems) {
                    GameModel game = cartItem.getGame();
                    int newStock = game.getStock() - cartItem.getQuantity();
                    game.setStock(Math.max(0, newStock));
                    gameService.updateGame(game);
                }
                

                PaymentModel payment = new PaymentModel();
                payment.setOrder(savedOrder);
                payment.setAmount(cartTotal);
                payment.setMethod(paymentMethod);
                payment.setStatus("COMPLETED");
                paymentService.addPayment(payment);
                

                cartService.clearCart(user);
                
                redirectAttributes.addFlashAttribute("successMessage", 
                    "🎉 Заказ успешно оформлен! Номер заказа: " + savedOrder.getId());
                return "redirect:/checkout/success";
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "❌ Ошибка при оформлении заказа: " + e.getMessage());
        }
        
        return "redirect:/checkout";
    }
    
    @GetMapping("/success")
    public String checkoutSuccess() {
        return "checkout-success";
    }
}