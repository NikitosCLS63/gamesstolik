package com.example.gamestolik.service;

import com.example.gamestolik.model.UserModel;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.util.List;
import java.util.Optional;

public interface UserService  extends UserDetailsService {
    UserModel addUser(UserModel user);
    UserModel updateUser(UserModel user);
    List<UserModel> findAllUsers();
    Optional<UserModel> getUserById(Long id);
    Optional<UserModel> getUserByEmail(String email);
    void deleteUser(Long id);
}
