package com.example.rfid_backend.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MobileKeyResponseDto {
    private Integer id;
    private String publicKey;    
    private String keyFingerprint; 
    private String deviceName;
    private Boolean isActive;
    private LocalDateTime assignedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private UserResponseDto user;
}
