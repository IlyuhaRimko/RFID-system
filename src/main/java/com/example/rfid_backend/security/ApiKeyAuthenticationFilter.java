package com.example.rfid_backend.security;

import java.io.IOException;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ApiKeyAuthenticationFilter extends OncePerRequestFilter {

    @Value("${api.key.rfid:YOUR_SECRET_API_KEY_HERE_CHANGE_ME}")
    private String validApiKey;

    @Override
    protected void doFilterInternal(
        HttpServletRequest request,
        HttpServletResponse response,
        FilterChain filterChain
    ) throws ServletException, IOException {

        String uri = request.getRequestURI();

        // Применяем только к /api/rfid
        if (uri.startsWith("/api/rfid") || uri.startsWith("/api/verify-mobile")) {
            String apiKey = request.getHeader("X-API-Key");
            
            if (apiKey != null && apiKey.equals(validApiKey)) {
                // API Key валиден - даем доступ с ролью DEVICE
                var authorities = List.of(new SimpleGrantedAuthority("ROLE_DEVICE"));
                var authentication = new UsernamePasswordAuthenticationToken(
                    "esp32-device", null, authorities
                );
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        }
        
        filterChain.doFilter(request, response);
    }
}