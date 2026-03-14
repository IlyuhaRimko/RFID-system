package com.example.rfid_backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.example.rfid_backend.security.ApiKeyAuthenticationFilter;
import com.example.rfid_backend.security.JwtAuthenticationFilter;

import lombok.RequiredArgsConstructor;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final ApiKeyAuthenticationFilter apiKeyAuthenticationFilter; 

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .cors(cors -> {})
            .sessionManagement(session -> 
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/**", "/ws/**").permitAll()
                .requestMatchers("/api/auth/activate-by-token").permitAll()
                .requestMatchers("/api/auth/request-activation").permitAll()
                .requestMatchers("/api/auth/mobile-login").permitAll() 
                .requestMatchers("/api/auth/request-password-reset").permitAll()
                .requestMatchers("/api/auth/reset-password").permitAll()
                .requestMatchers("/reset-password").permitAll()
                .requestMatchers("/activate").permitAll() 
                .requestMatchers("/api/users/**").authenticated() 
                .requestMatchers("/api/event-logs/**").authenticated()
                .requestMatchers("/api/contacts/**").authenticated() 
                .requestMatchers("/api/mobile-keys/**").authenticated()
                .requestMatchers("/api/rfid/**").hasAnyRole("ADMIN", "DEVICE") 
                .requestMatchers("/api/verify-mobile/**").hasAnyRole("ADMIN", "DEVICE") 
                .requestMatchers("/api/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .addFilterBefore(apiKeyAuthenticationFilter, UsernamePasswordAuthenticationFilter.class) // ← ДОБАВЛЕНО
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}