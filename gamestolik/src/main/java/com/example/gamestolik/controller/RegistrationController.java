package com.example.gamestolik.controller;

import com.example.gamestolik.model.RoleEnum;
import com.example.gamestolik.model.UserModel;
import com.example.gamestolik.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

@Controller
@RequestMapping("/registration")
public class RegistrationController {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public RegistrationController(UserService userService, PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
    }


    @GetMapping
    public String showRegistrationForm(Model model) {
        model.addAttribute("user", new UserModel());


        List<RoleEnum> roles = Arrays.asList(RoleEnum.SELLER, RoleEnum.BUYER);
        model.addAttribute("roles", roles);

        return "registration";
    }


    @PostMapping
    public String registerUser(@ModelAttribute("user") UserModel user, Model model) {
        // Защита от регистрации за ADMIN
        if (user.getRole() == RoleEnum.ADMIN) {
            model.addAttribute("error", "Регистрация за ADMIN запрещена!");
            return "registration";
        }


        if (userService.getUserByEmail(user.getEmail()).isPresent()) {
            model.addAttribute("error", "Email уже используется");
            return "registration";
        }

        // Кодируем пароль
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // Сохраняем пользователя
        userService.addUser(user);

        return "redirect:/login";
    }
}
