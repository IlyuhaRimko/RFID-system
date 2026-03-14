package com.example.rfid_backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class TokenActivationRequestDto {
    @NotBlank
    private String token; 
    
    @NotBlank
    private String newPassword;
}
