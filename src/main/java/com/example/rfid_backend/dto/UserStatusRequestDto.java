package com.example.rfid_backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UserStatusRequestDto {
    @NotBlank
    @Email
    private String email;
}
