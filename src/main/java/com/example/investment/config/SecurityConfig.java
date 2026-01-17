package com.example.investment.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests((requests) -> requests
                // Allow everyone to access login and register pages
                .requestMatchers("/register", "/login", "/css/**").permitAll()
                // Require login for everything else (Market, Portfolio, etc.)
                .anyRequest().authenticated()
            )
            .formLogin((form) -> form
                .loginPage("/login") // Our custom login page
                .defaultSuccessUrl("/", true) // Redirect to home on success
                .permitAll()
            )
            .logout((logout) -> logout.permitAll());

        return http.build();
    }

    // This tool encrypts passwords so they aren't stored as plain text
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}