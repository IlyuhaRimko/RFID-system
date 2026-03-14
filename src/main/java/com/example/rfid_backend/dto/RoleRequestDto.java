package com.example.rfid_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoleRequestDto {
    @NotBlank(message = "Название роли не может быть пустым")
    @Size(max = 50, message = "Название роли должно быть не более 50 символов")
    private String roleName;

    @Size(max = 255, message = "Описание должно быть не более 255 символов")
    private String description;
}
