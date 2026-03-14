package com.example.rfid_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RfidKeyRequestDto {
    @NotBlank(message = "RFID UID не может быть пустым")
    @Size(max = 50, message = "RFID UID должен быть не более 50 символов")
    private String rfidUid;

    @NotNull(message = "Статус активности не может быть пустым")
    private Boolean isActive;

    @NotNull(message = "ID пользователя не может быть пустым")
    private Integer userId; 
}