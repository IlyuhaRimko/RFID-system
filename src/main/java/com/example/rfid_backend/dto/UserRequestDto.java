package com.example.rfid_backend.dto;

import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.NotNull;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserRequestDto {
    @NotBlank(message = "Имя не может быть пустым")
    @Size(max = 100, message = "Имя должно быть не более 100 символов")
    private String firstName;

    @NotBlank(message = "Фамилия не может быть пустой")
    @Size(max = 100, message = "Фамилия должна быть не более 100 символов")
    private String lastName;

    @Size(max = 100, message = "Отчество должно быть не более 100 символов")
    private String surname;

    @NotNull(message = "Статус активности не может быть пустым")
    private Boolean isActive;

    private Set<Integer> roleIds; 
}