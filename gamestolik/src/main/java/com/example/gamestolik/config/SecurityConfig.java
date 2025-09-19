package com.example.gamestolik.config;

import com.example.gamestolik.service.UserService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    private final UserService userService;

    public SecurityConfig(UserService userService) {
        this.userService = userService;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        // Публичные страницы
                        .requestMatchers("/", "/registration/**", "/login", "/logout").permitAll()
                        .requestMatchers("/css/**", "/js/**", "/images/**", "/uploads/images/**").permitAll()
                        
                        // Страницы для покупателей (доступны всем аутентифицированным)
                        .requestMatchers("/catalog/**", "/cart/**", "/wishlist/my/**", "/my-orders/**", "/reviews/my/**").hasAnyAuthority("BUYER", "ADMIN")
                        
                        // Административные страницы (только для админов)
                        .requestMatchers("/admin/**", "/games/**", "/categories/**", "/users/**").hasAuthority("ADMIN")
                        .requestMatchers("/orders/**", "/payments/**", "/order-items/**").hasAuthority("ADMIN")
                        .requestMatchers("/reviews/admin/**", "/wishlist/admin/**").hasAuthority("ADMIN")
                        
                        // Страницы отзывов и списка желаний (для покупателей)
                        .requestMatchers("/reviews/my/**", "/wishlist/my/**").hasAnyAuthority("BUYER", "ADMIN")
                        
                        // Продавцы (страницы для продавцов и админов)
                        .requestMatchers("/seller/**").hasAnyAuthority("SELLER", "ADMIN")
                        

                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .successHandler((request, response, authentication) -> {
                            // Перенаправление в зависимости от роли
                            String role = authentication.getAuthorities().iterator().next().getAuthority();
                            switch (role) {
                                case "ADMIN" -> response.sendRedirect("/");
                                case "SELLER" -> response.sendRedirect("/");
                                case "BUYER" -> response.sendRedirect("/catalog"); // На каталог
                                default -> response.sendRedirect("/");
                            }
                        })
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                )
                .exceptionHandling(ex -> ex
                        .accessDeniedPage("/access-denied")
                );

        return http.build();
    }
}
