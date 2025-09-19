package com.example.gamestolik.config;
import com.example.gamestolik.model.RoleEnum;
import com.example.gamestolik.model.UserModel;
import com.example.gamestolik.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;


@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initAdmin(UserRepository userRepository, PasswordEncoder encoder) {
        return args -> {
            // Проверяем, есть ли уже админ
            if (userRepository.findByEmail("admin@mail.com").isEmpty()) {
                UserModel admin = new UserModel();
                admin.setName("Super Admin");
                admin.setEmail("admin@mail.com");
                admin.setPassword(encoder.encode("admin123"));
                admin.setRole(RoleEnum.ADMIN);

                userRepository.save(admin);
            } else {
                System.out.println("Админ уже существует, повторное создание пропущено");
            }
        };
    }
}