package com.example.rfid_backend.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginResponseDto {
    private String token;
    private String type = "Bearer";
    private Integer userId;
    private String username;
    private String role; // "ADMIN"
}