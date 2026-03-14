package com.example.rfid_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MobileKeyRequestDto {
    
    @NotBlank(message = "Public Key не может быть пустым")
    private String publicKey;
    
    private String deviceName;

    @NotNull(message = "Статус активности не может быть пустым")
    private Boolean isActive;

    private Integer userId; 
}
