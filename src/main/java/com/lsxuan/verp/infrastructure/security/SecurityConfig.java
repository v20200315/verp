package com.lsxuan.verp.infrastructure.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> auth
                        .requestMatchers("/mock/**").permitAll()   // Allow mock endpoints for load testing
                        .requestMatchers("/api/**").permitAll()
                        .anyRequest().authenticated()               // All other endpoints require authentication
                )
                .csrf(csrf -> csrf.disable());  // CSRF disabled: REST API, no browser form submission
        return http.build();
    }
}