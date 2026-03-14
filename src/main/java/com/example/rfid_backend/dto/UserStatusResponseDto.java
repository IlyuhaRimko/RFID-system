package com.example.rfid_backend.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserStatusResponseDto {
    private boolean exists;      // Существует ли пользователь с таким email
    private boolean passwordSet; // Установлен ли у него пароль
}
